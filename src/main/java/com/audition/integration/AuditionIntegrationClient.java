package com.audition.integration;

import static com.audition.common.constants.AuditionApiConstants.REQUEST_PARAM_POST_ID;
import static com.audition.common.constants.AuditionApiConstants.REQUEST_PARAM_USER_ID;

import com.audition.common.exception.SystemException;
import com.audition.configuration.JsonPlaceholderApiProperties;
import com.audition.model.AuditionPost;
import com.audition.model.AuditionPostComment;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class AuditionIntegrationClient {

    //@Autowired : Commenting this instead using best practice of constructor based injection
    private final RestTemplate restTemplate;
    private final JsonPlaceholderApiProperties properties;
    private final String postsUrl;
    private final String commentsUrl;

    public AuditionIntegrationClient(final RestTemplate restTemplate, final JsonPlaceholderApiProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
        this.postsUrl = properties.getBaseUrl() + properties.getPostsPath();
        this.commentsUrl = properties.getBaseUrl() + properties.getCommentsPath();
    }

    public List<AuditionPost> getPosts() {

        // TODO make RestTemplate call to get Posts from https://jsonplaceholder.typicode.com/posts -> Done
        final ResponseEntity<AuditionPost[]> response = restTemplate.getForEntity(postsUrl, AuditionPost[].class);
        final AuditionPost[] postsArray = response.getBody();
        return postsArray != null ? Arrays.asList(postsArray) : Collections.emptyList();
    }


    public List<AuditionPost> getPostsByUserId(final Integer userId) {
        final ResponseEntity<AuditionPost[]> response =
            restTemplate.getForEntity(postsUrl + REQUEST_PARAM_USER_ID.value(), AuditionPost[].class, userId);
        final AuditionPost[] postsArray = response.getBody();
        return postsArray != null ? Arrays.asList(postsArray) : Collections.emptyList();
    }


    public AuditionPost getPostByPostId(final String postId) {
        // TODO get post by post ID call from https://jsonplaceholder.typicode.com/posts/1 :-> Done
        try {
            return restTemplate.getForObject(postsUrl + "/" + postId, AuditionPost.class);
        } catch (final HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new SystemException("Cannot find a Post with id " + postId, "Resource Not Found", e);
            }

            // TODO Find a better way to handle the exception so that the original error message is not lost.
            //  Feel free to change this function. :-> Done
            throw new SystemException(
                e.getResponseBodyAsString() != null ? e.getResponseBodyAsString() : e.getMessage(),
                "External Service Error", e.getStatusCode().value(), e);
        } catch (final HttpServerErrorException e) {
            throw new SystemException("External service failure", "Service Unavailable", e);
        }
    }


    // TODO Write a method GET comments for a post from https://jsonplaceholder.typicode.com/posts/{postId}/comments - the comments must be returned as part of the post. -> Done
    public List<AuditionPostComment> getCommentsByPostId(final Integer postId,
        final boolean isPostIdPassByPathVariable) {
        try {
            final ResponseEntity<AuditionPostComment[]> response = fetchComments(postId, isPostIdPassByPathVariable);
            final AuditionPostComment[] postCommentsArray = response.getBody();
            return postCommentsArray != null ? Arrays.asList(postCommentsArray) : Collections.emptyList();

        } catch (final HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new SystemException("Cannot find Comments with post Id " + postId, "Resource Not Found", e);
            }
            // TODO Find a better way to handle the exception so that the original error message is not lost.
            //  Feel free to change this function. :-> Done
            throw new SystemException(
                e.getResponseBodyAsString() != null ? e.getResponseBodyAsString() : e.getMessage(),
                "External Service Error", e.getStatusCode().value(), e);
        } catch (final HttpServerErrorException e) {
            throw new SystemException("External service failure", HttpStatus.SERVICE_UNAVAILABLE.value(), e);
        }
    }

    
    // TODO write a method. GET comments for a particular Post from https://jsonplaceholder.typicode.com/comments?postId={postId}. :-> Done
    // The comments are a separate list that needs to be returned to the API consumers. Hint: this is not part of the AuditionPost pojo.
    public List<AuditionPostComment> getComments() {

        final ResponseEntity<AuditionPostComment[]> response =
            restTemplate.getForEntity(commentsUrl, AuditionPostComment[].class);
        final AuditionPostComment[] commentsArray = response.getBody();
        return commentsArray != null ? Arrays.asList(commentsArray) : Collections.emptyList();
    }


    private ResponseEntity<AuditionPostComment[]> fetchComments(final Integer postId,
        final boolean isPostIdPassByPathVariable) {
        if (isPostIdPassByPathVariable) {
            return restTemplate.getForEntity(postsUrl + "/" + postId + properties.getCommentsPath(),
                AuditionPostComment[].class);
        } else {
            return restTemplate.getForEntity(commentsUrl + REQUEST_PARAM_POST_ID.value(),
                AuditionPostComment[].class,
                postId);
        }
    }
}