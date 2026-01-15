package de.thws.kancli.application.domain.service;

import de.thws.kancli.adapters.out.persistence.repositories.TagRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskRepositoryImpl;
import de.thws.kancli.adapters.out.persistence.repositories.TaskTagRepositoryImpl;

import de.thws.kancli.application.domain.models.Tag;
import de.thws.kancli.application.domain.models.TagId;
import de.thws.kancli.application.domain.models.Task;
import de.thws.kancli.application.domain.models.TaskId;
import de.thws.kancli.application.domain.models.TaskTag;

import de.thws.kancli.application.domain.results.TagResult;
import de.thws.kancli.application.domain.results.TagsResult;
import de.thws.kancli.application.domain.results.TaskResult;

import de.thws.kancli.application.port.in.Result;
import de.thws.kancli.application.port.in.tag.*;

import de.thws.kancli.application.port.out.Page;
import de.thws.kancli.application.port.out.PageRequest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class TagService {
    //Helper: Check whether a repository result is not empty

    static boolean hasTag(TagResult r) {
        return r != null && !r.isEmpty();
    }

    static boolean hasTags(TagsResult r) {
        return r != null && !r.isEmpty();
    }

    static boolean hasTask(TaskResult r) {
        return r != null && !r.isEmpty();
    }

    //Checks if a string is null or empty.
    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
    //Updates the task’s updatedAt timestamp without changing its content
    private static void touchTask(Task task) {
        task.updateDescription(task.getDescription());
    }

    // Fail helpers

    static Result.Failure<Tag> tagNameMustNotBeBlank() {
        return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), "Tag name must not be blank");
    }

    static Result.Failure<Tag> tagNameAlreadyExists(String name) {
        return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(),
                "Tag name already exists: " + name);
    }

    static <T> Result.Failure<T> tagNotFound(TagId id) {
        return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                "Tag not found: " + id.value());
    }

    static <T> Result.Failure<T> taskNotFound(TaskId id) {
        return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                "Task not found: " + id.value());
    }

    static Result.Failure<Tag> tagCouldNotBeCreated() {
        return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "Tag could not be created");
    }

    static Result.Failure<Task> couldNotAddTagToTask() {
        return new Result.Failure<>(Result.ERROR.CONFLICT.name(), "Could not add tag to task");
    }

    // Create tag (unique name)
    @ApplicationScoped
    public static class CreateTagHandler implements CreateTag {

        @Inject
        TagRepositoryImpl tagRepo;

        @Override
        @Transactional
        public Result<Tag> execute(String name) {

            if (isBlank(name)) {
                return TagService.tagNameMustNotBeBlank();
            }

            if (hasTag(tagRepo.findByName(name))) {
                return TagService.tagNameAlreadyExists(name);
            }

            try {
                Tag created = tagRepo.create(Tag.createNew(name)).getResult();
                return new Result.Success<>(created);
            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.VALIDATION_ERROR.name(), e.getMessage());
            } catch (Exception e) {
                return TagService.tagCouldNotBeCreated();
            }
        }
    }

    // Get tag: Load one tag
    @ApplicationScoped
    public static class GetTagHandler implements GetTag {

        @Inject
        TagRepositoryImpl tagRepo;

        @Override
        public Result<Tag> execute(TagId id) {
            TagResult r = tagRepo.findById(id);
            if (!hasTag(r)) {
                return tagNotFound(id);
            }
            return new Result.Success<>(r.getResult());
        }
    }

    // Get all tags (paged + optional filter)
    @ApplicationScoped
    public static class GetAllTagsHandler implements GetAllTags {

        @Inject
        TagRepositoryImpl tagRepo;

        @Override
        public Page<Tag> execute(GetAllTagsQuery query) {

            PageRequest pr = query.pageRequest();
            TagsResult r = tagRepo.findAll(pr);

            if (query.nameFilter() != null && !query.nameFilter().isBlank()) {
                r = tagRepo.findByNameContaining(query.nameFilter(), pr);
            }


            long total = r.getTotalNumberOfResult();
            int totalPages = (int) Math.ceil((double) total / (double) pr.size());

            return new Page<>(r.getResult(), pr.page(), pr.size(), total, totalPages);
        }
    }

// Delete tag
    @ApplicationScoped
    public static class DeleteTagHandler implements DeleteTag {

        @Inject
        TagRepositoryImpl tagRepo;

        @Override
        @Transactional
        public Result<Void> execute(TagId id) {
            if (!hasTag(tagRepo.findById(id))) {
                return tagNotFound(id);
            }

            tagRepo.deleteById(id);
            return new Result.Success<>(null);
        }
    }

// Add tag to task (no duplicates + task updatedAt)
    @ApplicationScoped
    public static class AddTagToTaskHandler implements AddTagToTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Inject
        TagRepositoryImpl tagRepo;

        @Inject
        TaskTagRepositoryImpl taskTagRepo;

        @Override
        @Transactional
        public Result<Task> execute(AddTagCommand command) {

            TaskResult taskRes = taskRepo.findById(command.taskId());
            if (!hasTask(taskRes)) {
                return TagService.taskNotFound(command.taskId());
            }

            if (!hasTag(tagRepo.findById(command.tagId()))) {
                return TagService.tagNotFound(command.tagId());
            }


            // already exists? -> check current tags
            TagsResult existingTags = tagRepo.findByTaskId(command.taskId(), PageRequest.of(0, PageRequest.MAX_SIZE));
            boolean already = hasTags(existingTags) && existingTags.getResult().stream()
                    .anyMatch(t -> t.getId() != null && t.getId().equals(command.tagId()));
            if (already) {
                return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(),
                        "Tag already assigned to task (tagId: " + command.tagId().value()
                                + ", taskId: " + command.taskId().value() + ")");
            }

            try {
                taskTagRepo.save(TaskTag.create(command.taskId(), command.tagId()));

                Task task = taskRes.getResult();
                touchTask(task);
                taskRepo.update(task);

                return new Result.Success<>(task);

            } catch (IllegalArgumentException e) {
                return new Result.Failure<>(Result.ERROR.ALREADY_EXISTS.name(), e.getMessage());
            } catch (Exception e) {
                return TagService.couldNotAddTagToTask();
            }
        }
    }

    @ApplicationScoped
    public static class RemoveTagFromTaskHandler implements RemoveTagFromTask {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Inject
        TagRepositoryImpl tagRepo;

        @Inject
        TaskTagRepositoryImpl taskTagRepo;

        @Override
        @Transactional
        public Result<Task> execute(TaskId taskId, TagId tagId) {

            TaskResult taskRes = taskRepo.findById(taskId);
            if (!hasTask(taskRes)) {
                return TagService.taskNotFound(taskId);
            }

            if (!hasTag(tagRepo.findById(tagId))) {
                return TagService.tagNotFound(tagId);
            }

            TagsResult existingTags = tagRepo.findByTaskId(taskId, PageRequest.of(0, PageRequest.MAX_SIZE));
            boolean assigned = hasTags(existingTags) && existingTags.getResult().stream()
                    .anyMatch(t -> t.getId() != null && t.getId().equals(tagId));
            if (!assigned) {
                return new Result.Failure<>(Result.ERROR.NOT_FOUND.name(),
                        "Tag is not assigned to task (tagId: " + tagId.value()
                                + ", taskId: " + taskId.value() + ")");
            }

            taskTagRepo.delete(taskId, tagId);

            Task task = taskRes.getResult();
            touchTask(task);
            taskRepo.update(task);

            return new Result.Success<>(task);
        }
    }

    // Get task tags: List all tags of a task
    @ApplicationScoped
    public static class GetTaskTagsHandler implements GetTaskTags {

        @Inject
        TaskRepositoryImpl taskRepo;

        @Inject
        TagRepositoryImpl tagRepo;

        @Override
        public Result<List<Tag>> execute(TaskId taskId) {

            if (!hasTask(taskRepo.findById(taskId))) {
                return TagService.taskNotFound(taskId);
            }

            TagsResult r = tagRepo.findByTaskId(taskId, PageRequest.of(0, PageRequest.MAX_SIZE));
            List<Tag> tags = r != null ? r.getResult() : new ArrayList<>();
            return new Result.Success<>(tags);
        }
    }
}
