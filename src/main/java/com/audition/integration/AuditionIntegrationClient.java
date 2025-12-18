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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class AuditionIntegrationClient {

    private static final Logger log =
        LoggerFactory.getLogger(AuditionIntegrationClient.class);

    //@Autowired : Commenting this instead using best practice of constructor based injection
    private final RestTemplate restTemplate;
    private final JsonPlaceholderApiProperties properties;
    private final String POSTS_URL;
    private final String COMMENTS_URL;

    public AuditionIntegrationClient(RestTemplate restTemplate, JsonPlaceholderApiProperties properties) {
        this.restTemplate = restTemplate;
        this.properties = properties;
        this.POSTS_URL = properties.getBaseUrl() + properties.getPostsPath();
        this.COMMENTS_URL = properties.getBaseUrl() + properties.getCommentsPath();
    }

    public List<AuditionPost> getPosts() {

        // TODO make RestTemplate call to get Posts from https://jsonplaceholder.typicode.com/posts -> Done
        ResponseEntity<AuditionPost[]> response = restTemplate.getForEntity(POSTS_URL, AuditionPost[].class);
        AuditionPost[] postsArray = response.getBody();
        return postsArray != null ? Arrays.asList(postsArray) : Collections.emptyList();
    }


    public List<AuditionPost> getPostsByUserId(final Integer userId) {
        ResponseEntity<AuditionPost[]> response =
            restTemplate.getForEntity(POSTS_URL + REQUEST_PARAM_USER_ID, AuditionPost[].class, userId);
        AuditionPost[] postsArray = response.getBody();
        return postsArray != null ? Arrays.asList(postsArray) : Collections.emptyList();
    }


    public AuditionPost getPostByPostId(final String postId) {
        // TODO get post by post ID call from https://jsonplaceholder.typicode.com/posts/1 :-> Done
        try {
            return restTemplate.getForObject(POSTS_URL + "/" + postId, AuditionPost.class);
        } catch (final HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new SystemException("Cannot find a Post with id " + postId, "Resource Not Found", 404);
            } else if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new SystemException("User is not authorized to call external service", e);
            } else {
                // TODO Find a better way to handle the exception so that the original error message is not lost.
                //  Feel free to change this function. :-> Done
                throw new SystemException(
                    e.getResponseBodyAsString() != null ? e.getResponseBodyAsString() : e.getMessage(),
                    "External Service Error", e.getStatusCode().value(), e);
            }
        } catch (HttpServerErrorException e) {
            throw new SystemException("External service failure", "Service Unavailable", e);
        }
    }

    // TODO Write a method GET comments for a post from https://jsonplaceholder.typicode.com/posts/{postId}/comments - the comments must be returned as part of the post. -> Done
    public List<AuditionPostComment> getCommentsByPostId(final Integer postId, boolean isPostIdPassByPathVariable) {
        try {

            ResponseEntity<AuditionPostComment[]> response =
                (isPostIdPassByPathVariable ?
                    restTemplate.getForEntity(POSTS_URL + "/" + postId + properties.getCommentsPath(),
                        AuditionPostComment[].class)
                    :
                        restTemplate.getForEntity(COMMENTS_URL + REQUEST_PARAM_POST_ID, AuditionPostComment[].class,
                            postId));

            AuditionPostComment[] postCommentsArray = response.getBody();
            return postCommentsArray != null ? Arrays.asList(postCommentsArray) : Collections.emptyList();

        } catch (final HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new SystemException("Cannot find Comments with post Id " + postId, "Resource Not Found", 404);
            } else {
                // TODO Find a better way to handle the exception so that the original error message is not lost.
                //  Feel free to change this function. :-> Done

                throw new SystemException(
                    e.getResponseBodyAsString() != null ? e.getResponseBodyAsString() : e.getMessage(),
                    "External Service Error",
                    e.getStatusCode().value(),
                    e
                );
            }
        } catch (HttpServerErrorException e) {
            throw new SystemException("External service failure", HttpStatus.SERVICE_UNAVAILABLE.value(), e);
        }
    }

    // TODO write a method. GET comments for a particular Post from https://jsonplaceholder.typicode.com/comments?postId={postId}. :-> Done
    // The comments are a separate list that needs to be returned to the API consumers. Hint: this is not part of the AuditionPost pojo.
    public List<AuditionPostComment> getComments() {

        ResponseEntity<AuditionPostComment[]> response =
            restTemplate.getForEntity(COMMENTS_URL, AuditionPostComment[].class);
        AuditionPostComment[] commentsArray = response.getBody();
        return commentsArray != null ? Arrays.asList(commentsArray) : Collections.emptyList();
    }

}
