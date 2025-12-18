package com.audition.service;

import com.audition.integration.AuditionIntegrationClient;
import com.audition.model.AuditionPost;
import com.audition.model.AuditionPostComment;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuditionService {

    private final AuditionIntegrationClient auditionIntegrationClient;

    public AuditionService(final AuditionIntegrationClient auditionIntegrationClient) {
        this.auditionIntegrationClient = auditionIntegrationClient;
    }

    public List<AuditionPost> getPosts() {
        return auditionIntegrationClient.getPosts();
    }

    public AuditionPost getPostByPostId(final String postId) {
        return auditionIntegrationClient.getPostByPostId(postId);
    }

    public List<AuditionPost> getPostsByUserId(final Integer userId) {
        return auditionIntegrationClient.getPostsByUserId(userId);
    }

    public List<AuditionPostComment> getComments() {
        return auditionIntegrationClient.getComments();
    }

    public List<AuditionPostComment> getCommentsByPostId(final Integer postId,
        final boolean isPostIdPassByPathVariable) {
        return auditionIntegrationClient.getCommentsByPostId(postId, isPostIdPassByPathVariable);
    }
}
