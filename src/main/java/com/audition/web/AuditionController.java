package com.audition.web;

import com.audition.model.AuditionPost;
import com.audition.model.AuditionPostComment;
import com.audition.service.AuditionService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
public class AuditionController {

    private final AuditionService auditionService;

    public AuditionController(AuditionService auditionService) {
        this.auditionService = auditionService;
    }

    private static final Logger log =
        LoggerFactory.getLogger(AuditionController.class);

    // TODO Add a query param that allows data filtering. The intent of the filter is at developers discretion.-> Done
    @RequestMapping(value = "/posts", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<AuditionPost> getPosts(@RequestParam(required = false)
    @Min(value = 1, message = "userId must be greater than 0") Integer userId) {

        // TODO Add logic that filters response data based on the query param -> Done
        if (ObjectUtils.isEmpty(userId)) {
            return auditionService.getPosts();
        } else {
            return auditionService.getPostsByUserId(userId);
        }
    }

    @RequestMapping(value = "/posts/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody AuditionPost getPostsByPostId(@PathVariable("id")
    @NotBlank(message = "Post id cannot be blank")
    @Pattern(regexp = "^[1-9]\\d*$", message = "Post id must be a positive number") final String postId) {

        // TODO Add input validation -> Done
        return auditionService.getPostByPostId(postId);
    }


    // TODO Add additional methods to return comments for each post. Hint: Check https://jsonplaceholder.typicode.com/ -> Done
    @RequestMapping(value = "/posts/{id}/comments", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<AuditionPostComment> getPostComments(@PathVariable("id")
    @Min(value = 1, message = "Post id must be greater than 0") Integer postId) {

        boolean isPostIdPassByPathVariable = true;
        return auditionService.getCommentsByPostId(postId, isPostIdPassByPathVariable);
    }


    @RequestMapping(value = "/comments", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<AuditionPostComment> getComments(@RequestParam(required = false)
    @Min(value = 1, message = "postId must be greater than 0") Integer postId) {

        if (ObjectUtils.isEmpty(postId)) {
            return auditionService.getComments();
        } else {
            boolean isPostIdPassByPathVariable = false;
            return auditionService.getCommentsByPostId(postId, isPostIdPassByPathVariable);
        }
    }
}
