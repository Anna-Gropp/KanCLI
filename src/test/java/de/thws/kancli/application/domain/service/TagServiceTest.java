package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.TagRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskTagRepositoryImpl;

import de.thws.kancli.application.domain.models.*;
import de.thws.kancli.application.domain.results.*;

import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.tag.AddTagToTask;
import de.thws.kancli.application.port.in.tag.CreateTag;
import de.thws.kancli.application.port.out.PageRequest;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class TagServiceTest {

// In-memory fakes: Replace database with memory objects

    static class FakeTaskRepo extends TaskRepositoryImpl {
        private final Map<Long, Task> byId = new HashMap<>();

        void put(Task t) { byId.put(t.getId().value(), t); }

        @Override
        public TaskResult findById(TaskId id) {
            Task t = byId.get(id.value());
            return t == null ? new TaskResult() : new TaskResult(t);
        }

        @Override
        public TaskResult update(Task task) {
            if (!task.hasId()) throw new IllegalArgumentException("Task must have id");
            byId.put(task.getId().value(), task);
            return new TaskResult(task);
        }
    }

    static class FakeTaskTagRepo extends TaskTagRepositoryImpl {
        // taskId -> set(tagId)
        private final Map<Long, Set<Long>> tagsByTask = new HashMap<>();

        void add(TaskId tid, TagId tagId) {
            tagsByTask.computeIfAbsent(tid.value(), _k -> new HashSet<>()).add(tagId.value());
        }

        void remove(TaskId tid, TagId tagId) {
            tagsByTask.computeIfAbsent(tid.value(), _k -> new HashSet<>()).remove(tagId.value());
        }

        Set<Long> getTags(TaskId tid) {
            return tagsByTask.getOrDefault(tid.value(), Set.of());
        }

        @Override
        public NoContentResult save(TaskTag taskTag) {
            if (taskTag == null) throw new IllegalArgumentException("TaskTag is null");
            boolean ok = tagsByTask
                    .computeIfAbsent(taskTag.getTaskId().value(), _k -> new HashSet<>())
                    .add(taskTag.getTagId().value());
            if (!ok) {
                throw new IllegalArgumentException("TaskTag with this combination already exists");
            }
            return new NoContentResult();
        }

        @Override
        public NoContentResult delete(TaskId taskId, TagId tagId) {
            tagsByTask.computeIfAbsent(taskId.value(), _k -> new HashSet<>()).remove(tagId.value());
            return new NoContentResult();
        }
    }

    static class FakeTagRepo extends TagRepositoryImpl {
        private long seq = 1;
        private final Map<Long, Tag> byId = new HashMap<>();
        private final Map<String, Tag> byName = new HashMap<>();

        FakeTaskTagRepo taskTagRepo;

        void put(Tag t) { byId.put(t.getId().value(), t); byName.put(t.getName(), t); }

        @Override
        public TagResult findByName(String name) {
            Tag t = byName.get(name);
            return t == null ? new TagResult() : new TagResult(t);
        }

        @Override
        public TagResult findById(TagId id) {
            Tag t = byId.get(id.value());
            return t == null ? new TagResult() : new TagResult(t);
        }

        @Override
        public TagResult create(Tag tag) {
            if (tag.hasId()) throw new IllegalArgumentException("New tag must not have an ID");
            if (byName.containsKey(tag.getName())) throw new IllegalArgumentException("Duplicate name");

            long id = seq++;
            Tag stored = Tag.reconstitute(TagId.of(id), tag.getName());
            byId.put(id, stored);
            byName.put(stored.getName(), stored);
            return new TagResult(stored);
        }

        @Override
        public NoContentResult deleteById(TagId id) {
            Tag t = byId.remove(id.value());
            if (t != null) byName.remove(t.getName());
            return new NoContentResult();
        }

        @Override
        public TagsResult findByTaskId(TaskId taskId, PageRequest pageRequest) {
            if (taskTagRepo == null) return new TagsResult(List.of(), 0);

            List<Tag> tags = taskTagRepo.getTags(taskId).stream()
                    .map(byId::get)
                    .filter(Objects::nonNull)
                    .toList();

            return new TagsResult(tags, tags.size());
        }
    }

// Helpers

    private static Task task(long id) {
        LocalDateTime t = LocalDateTime.now().minusDays(1);
        return Task.reconstitute(
                TaskId.of(id),
                "Task1",
                "desc",
                TaskState.TODO,
                TaskCategory.BUG,
                ProjectId.of(1L),
                null,
                t,
                t
        );
    }

    private static Tag tag(long id, String name) {
        return Tag.reconstitute(TagId.of(id), name);
    }

    private static TaskId tid(long id) { return TaskId.of(id); }
    private static TagId tagId(long id) { return TagId.of(id); }

// Tests: Create tag

    @Test
    void createTag_success() {
        FakeTagRepo tagRepo = new FakeTagRepo();

        var handler = new TagService.CreateTagHandler();
        handler.tagRepo = tagRepo;

        Result<Tag> res = handler.execute("backend");

        assertTrue(res.isSuccess());
        assertEquals("backend", res.getValue().orElseThrow().getName());
    }

    @Test
    void createTag_duplicateName() {
        FakeTagRepo tagRepo = new FakeTagRepo();
        tagRepo.create(Tag.createNew("backend"));

        var handler = new TagService.CreateTagHandler();
        handler.tagRepo = tagRepo;

        Result<Tag> res = handler.execute("backend");

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.ALREADY_EXISTS.name(), res.getErrorCode().orElseThrow());
    }

// Tests: Add to task

    @Test
    void addToTask_success_updatesUpdatedAt() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        FakeTaskTagRepo taskTagRepo = new FakeTaskTagRepo();
        FakeTagRepo tagRepo = new FakeTagRepo();
        tagRepo.taskTagRepo = taskTagRepo;

        Task t = task(10);
        taskRepo.put(t);

        Tag tag = tagRepo.create(Tag.createNew("prio")).getResult();

        LocalDateTime before = t.getUpdatedAt();

        var handler = new TagService.AddTagToTaskHandler();
        handler.taskRepo = taskRepo;
        handler.tagRepo = tagRepo;
        handler.taskTagRepo = taskTagRepo;

        Result<Task> res = handler.execute(new AddTagToTask.AddTagCommand(
                tid(10), tag.getId()
        ));

        assertTrue(res.isSuccess());

        Task after = taskRepo.findById(tid(10)).getResult();
        assertTrue(after.getUpdatedAt().isAfter(before));
    }

    @Test
    void addToTask_taskNotFound() {
        FakeTaskRepo taskRepo = new FakeTaskRepo(); // empty
        FakeTaskTagRepo taskTagRepo = new FakeTaskTagRepo();
        FakeTagRepo tagRepo = new FakeTagRepo();

        Tag tag = tagRepo.create(Tag.createNew("prio")).getResult();

        var handler = new TagService.AddTagToTaskHandler();
        handler.taskRepo = taskRepo;
        handler.tagRepo = tagRepo;
        handler.taskTagRepo = taskTagRepo;

        Result<Task> res = handler.execute(new AddTagToTask.AddTagCommand(
                tid(1), tag.getId()
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
    }

    @Test
    void addToTask_tagNotFound() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        taskRepo.put(task(10));

        FakeTaskTagRepo taskTagRepo = new FakeTaskTagRepo();
        FakeTagRepo tagRepo = new FakeTagRepo();

        var handler = new TagService.AddTagToTaskHandler();
        handler.taskRepo = taskRepo;
        handler.tagRepo = tagRepo;
        handler.taskTagRepo = taskTagRepo;

        Result<Task> res = handler.execute(new AddTagToTask.AddTagCommand(
                tid(10), tagId(999)
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.NOT_FOUND.name(), res.getErrorCode().orElseThrow());
    }

    @Test
    void addToTask_alreadyExists() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        FakeTaskTagRepo taskTagRepo = new FakeTaskTagRepo();
        FakeTagRepo tagRepo = new FakeTagRepo();
        tagRepo.taskTagRepo = taskTagRepo;

        taskRepo.put(task(10));
        Tag tag = tagRepo.create(Tag.createNew("prio")).getResult();

        // pre-assign
        taskTagRepo.save(TaskTag.create(tid(10), tag.getId()));

        var handler = new TagService.AddTagToTaskHandler();
        handler.taskRepo = taskRepo;
        handler.tagRepo = tagRepo;
        handler.taskTagRepo = taskTagRepo;

        Result<Task> res = handler.execute(new AddTagToTask.AddTagCommand(
                tid(10), tag.getId()
        ));

        assertTrue(res.isFailure());
        assertEquals(Result.ERROR.ALREADY_EXISTS.name(), res.getErrorCode().orElseThrow());
    }

// Tests: Remove from task

    @Test
    void removeFromTask_success_updatesUpdatedAt() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        FakeTaskTagRepo taskTagRepo = new FakeTaskTagRepo();
        FakeTagRepo tagRepo = new FakeTagRepo();
        tagRepo.taskTagRepo = taskTagRepo;

        Task t = task(10);
        taskRepo.put(t);

        Tag tag = tagRepo.create(Tag.createNew("prio")).getResult();
        taskTagRepo.save(TaskTag.create(tid(10), tag.getId()));

        LocalDateTime before = t.getUpdatedAt();

        var handler = new TagService.RemoveTagFromTaskHandler();
        handler.taskRepo = taskRepo;
        handler.tagRepo = tagRepo;
        handler.taskTagRepo = taskTagRepo;

        Result<Task> res = handler.execute(tid(10), tag.getId());

        assertTrue(res.isSuccess());

        Task after = taskRepo.findById(tid(10)).getResult();
        assertTrue(after.getUpdatedAt().isAfter(before));
    }

// Tests: Get task tags

    @Test
    void getTaskTags_success() {
        FakeTaskRepo taskRepo = new FakeTaskRepo();
        FakeTaskTagRepo taskTagRepo = new FakeTaskTagRepo();
        FakeTagRepo tagRepo = new FakeTagRepo();
        tagRepo.taskTagRepo = taskTagRepo;

        taskRepo.put(task(10));

        Tag t1 = tagRepo.create(Tag.createNew("a")).getResult();
        Tag t2 = tagRepo.create(Tag.createNew("b")).getResult();

        taskTagRepo.save(TaskTag.create(tid(10), t1.getId()));
        taskTagRepo.save(TaskTag.create(tid(10), t2.getId()));

        var handler = new TagService.GetTaskTagsHandler();
        handler.taskRepo = taskRepo;
        handler.tagRepo = tagRepo;

        Result<List<Tag>> res = handler.execute(tid(10));

        assertTrue(res.isSuccess());
        assertEquals(2, res.getValue().orElseThrow().size());
    }
}
