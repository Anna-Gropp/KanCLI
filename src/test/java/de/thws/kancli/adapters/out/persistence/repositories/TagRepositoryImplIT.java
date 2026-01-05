package de.thws.kancli.adapters.out.persistence.repositories;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskCategory;
import de.thws.kancli.application.domain.models.Project;
import de.thws.kancli.application.domain.models.ProjectId;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskTag;
import de.thws.kancli.application.domain.results.NoContentResult;
import de.thws.kancli.application.domain.results.TagsResult;
import de.thws.kancli.application.domain.results.TaskResult;
import de.thws.kancli.application.port.out.PageRequest;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

@QuarkusTest
public class TagRepositoryImplIT {

    @Inject
    TagRepositoryImpl tagRepository;

    @Inject
    EntityManager entityManager;

    @Inject
    ProjectRepositoryImpl projectRepository;

    @Inject
    TaskRepositoryImpl taskRepository;

    @Inject
    TaskTagRepositoryImpl taskTagRepository;

    private static int tagCounter = 0;

    private Tag createAndPersistTag(String name) {
        Tag tag = Tag.createNew(name);
        return tagRepository.create(tag).getResult();
    }

    @Test
    @TestTransaction
    public void create_shouldPersistTag_whenNoIdProvided() {
        String name = "Tag-" + (++tagCounter);
        Tag tag = Tag.createNew(name);
        Tag persisted = tagRepository.create(tag).getResult();
        assertNotNull(persisted);
        assertNotNull(persisted.getId());
        assertEquals(name, persisted.getName());
    }

    @Test
    @TestTransaction
    public void create_shouldFail_whenIdProvided() {
        Tag tag = Tag.reconstitute(new TagId(9999L), "TagWithId");
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> tagRepository.create(tag));
        assertTrue(e.getMessage().contains("must not have an ID"));
    }

    @Test
    @TestTransaction
    public void update_shouldModifyTagNameCorrectly() {
        Tag tag = createAndPersistTag("OldName-" + (++tagCounter));
        Tag updated = Tag.reconstitute(tag.getId(), "NewName-" + tagCounter);
        Tag result = tagRepository.update(updated).getResult();
        assertEquals("NewName-" + tagCounter, result.getName());
    }

    @Test
    @TestTransaction
    public void update_shouldFail_whenTagDoesNotExist() {
        Tag tag = Tag.reconstitute(new TagId(999999L), "Nonexistent");
        assertThrows(IllegalArgumentException.class, () -> tagRepository.update(tag));
    }

    @Test
    @TestTransaction
    public void update_shouldFail_whenIdNotProvided() {
        Tag tag = Tag.createNew("NoIdTag");
        assertThrows(IllegalArgumentException.class, () -> tagRepository.update(tag));
    }

    @Test
    @TestTransaction
    public void deleteById_shouldRemoveTag() {
        Tag tag = createAndPersistTag("ToDelete-" + (++tagCounter));
        NoContentResult result = tagRepository.deleteById(tag.getId());
        assertNotNull(result);
        Tag found = tagRepository.findById(tag.getId()).getResult();
        assertNull(found);
    }

    @Test
    @TestTransaction
    public void deleteById_shouldNotFail_whenTagDoesNotExist() {
        NoContentResult result = tagRepository.deleteById(new TagId(999999L));
        assertNotNull(result);
    }

    @Test
    @TestTransaction
    public void findById_shouldReturnTag_whenExists() {
        Tag tag = createAndPersistTag("Find" + (++tagCounter));
        Tag found = tagRepository.findById(tag.getId()).getResult();
        assertEquals(tag.getId(), found.getId());
    }

    @Test
    @TestTransaction
    public void findById_shouldReturnEmpty_whenNotExists() {
        Tag found = tagRepository.findById(new TagId(999999L)).getResult();
        assertNull(found);
    }

    @Test
    @TestTransaction
    public void findByName_shouldReturnTag_whenExists() {
        String name = "TagByName-" + (++tagCounter);
        Tag tag = createAndPersistTag(name);

        Tag found = tagRepository.findByName(name).getResult();
        assertNotNull(found);
        assertEquals(tag.getId(), found.getId());
        assertEquals(name, found.getName());
    }

    @Test
    @TestTransaction
    public void findByName_shouldReturnEmpty_whenNotExists() {
        Tag found = tagRepository.findByName("NonexistentTag-" + (++tagCounter)).getResult();
        assertNull(found);
    }

    @Test
    @TestTransaction
    public void findByNameContaining_shouldReturnMatchingTags() {
        String baseName = "ContainsTag-" + (++tagCounter);
        Tag tag1 = createAndPersistTag(baseName + "-A");
        Tag tag2 = createAndPersistTag(baseName + "-B");
        createAndPersistTag("OtherTag-" + (++tagCounter)); 

        TagsResult result = tagRepository.findByNameContaining(baseName, PageRequest.of(0, 10));
        assertEquals(2, result.getResult().size());
        assertTrue(result.getResult().stream().allMatch(t -> t.getName().contains(baseName)));
    }

    @Test
    @TestTransaction
    public void findByNameContaining_shouldReturnEmpty_whenNoMatch() {
        TagsResult result = tagRepository.findByNameContaining("NoMatchTag-" + (++tagCounter), PageRequest.of(0, 10));
        assertEquals(0, result.getResult().size());
    }

    @Test
    @TestTransaction
    public void findByTaskId_shouldReturnTagsAssignedToTask() {
        Project project = Project.createNew("TagTestProject", "desc");
        ProjectId projectId = projectRepository.create(project).getResult().getId();

        Task task = Task.createNew(
            "TaskForTagTest", "desc", TaskCategory.FEATURE, projectId, null
        );
        TaskResult taskResult = taskRepository.create(task);
        TaskId taskId = taskResult.getResult().getId();

        Tag tag1 = createAndPersistTag("TaskTag1-" + (++tagCounter));
        Tag tag2 = createAndPersistTag("TaskTag2-" + (++tagCounter));

        taskTagRepository.save(TaskTag.create(taskId, tag1.getId()));
        taskTagRepository.save(TaskTag.create(taskId, tag2.getId()));
        entityManager.flush();

        TagsResult result = tagRepository.findByTaskId(taskId, PageRequest.of(0, 10));
        assertEquals(2, result.getResult().size());
        assertTrue(result.getResult().stream().anyMatch(t -> t.getId().equals(tag1.getId())));
        assertTrue(result.getResult().stream().anyMatch(t -> t.getId().equals(tag2.getId())));
    }

    @Test
    @TestTransaction
    public void findByTaskId_shouldReturnEmpty_whenNoTagsAssigned() {
        TaskId taskId = new TaskId(9999L); 
        TagsResult result = tagRepository.findByTaskId(taskId, PageRequest.of(0, 10));
        assertEquals(0, result.getResult().size());
    }
}
