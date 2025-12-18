package com.audition.web;

import com.audition.common.logging.AuditionLogger;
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

    private static final Logger LOG = LoggerFactory.getLogger(AuditionController.class);
    private final AuditionService auditionService;
    private final AuditionLogger logger;

    public AuditionController(final AuditionService auditionService, final AuditionLogger auditionLogger) {
        this.auditionService = auditionService;
        this.logger = auditionLogger;
    }


    // TODO Add a query param that allows data filtering. The intent of the filter is at developers discretion.-> Done
    @RequestMapping(value = "/posts", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<AuditionPost> getPosts(@RequestParam(required = false)
    @Min(value = 1, message = "userId must be greater than 0") final Integer userId) {

        // TODO Add logic that filters response data based on the query param -> Done
        if (ObjectUtils.isEmpty(userId)) {
            logger.debug(LOG, "Post API called with user id : " + userId);
            return auditionService.getPosts();
        } else {
            return auditionService.getPostsByUserId(userId);
        }
    }


    @RequestMapping(value = "/posts/{id}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody AuditionPost getPostsByPostId(@PathVariable("id")
    @NotBlank(message = "Post id cannot be blank")
    @Pattern(regexp = "^[1-9]\\d*$", message = "Post id must be a positive number") final String postId) {

        // TODO Add input validation -> Done Tushar: Add validation here
        return auditionService.getPostByPostId(postId);
    }


    // TODO Add additional methods to return comments for each post. Hint: Check https://jsonplaceholder.typicode.com/ -> Done
    @RequestMapping(value = "/posts/{id}/comments", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<AuditionPostComment> getPostComments(@PathVariable("id")
    @Min(value = 1, message = "Post id must be greater than 0") final Integer postId) {

        final boolean isPostIdPassByPathVariable = true;
        logger.debug(LOG, "Comments API called for the post id : " + postId);
        return auditionService.getCommentsByPostId(postId, isPostIdPassByPathVariable);
    }


    @RequestMapping(value = "/comments", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public @ResponseBody List<AuditionPostComment> getComments(@RequestParam(required = false)
    @Min(value = 1, message = "postId must be greater than 0") final Integer postId) {

        if (ObjectUtils.isEmpty(postId)) {
            return auditionService.getComments();
        } else {
            final boolean isPostIdPassByPathVariable = false;
            return auditionService.getCommentsByPostId(postId, isPostIdPassByPathVariable);
        }
    }
}
