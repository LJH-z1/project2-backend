package ljw.back.service;

import ljw.back.entity.Comment;
import ljw.back.entity.News;
import ljw.back.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class CommentService {
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private NewsService newsService;

    @Autowired
    private ImageStorageService imageStorageService;

    public List<Comment> getCommentsByNewsId(Long newsId) {
        return commentRepository.findByNewsIdOrderByTimeDesc(newsId);
    }

    public Comment addComment(Long newsId, String user, Comment.VoteType vote, String comment, String imageUrl) {
        Comment newComment = new Comment();
        newComment.setNewsId(newsId);
        newComment.setUser(user);
        newComment.setVote(vote);
        newComment.setComment(comment);
        String persistedImage = imageStorageService.storeImageIfNeeded(imageUrl, "comments");
        newComment.setImageUrl(persistedImage);
        newComment.setTime(LocalDateTime.now());
        
        Comment saved = commentRepository.save(newComment);
        
        // 更新新闻状态
        updateNewsStatusByVotes(newsId);
        
        return saved;
    }

    public Map<String, Long> getVoteStats(Long newsId) {
        Map<String, Long> stats = new HashMap<>();
        Long fakeCount = commentRepository.countByNewsIdAndVote(newsId, Comment.VoteType.fake);
        Long realCount = commentRepository.countByNewsIdAndVote(newsId, Comment.VoteType.real);
        stats.put("fake", fakeCount);
        stats.put("real", realCount);
        return stats;
    }

    private void updateNewsStatusByVotes(Long newsId) {
        Map<String, Long> stats = getVoteStats(newsId);
        Long fakeCount = stats.get("fake");
        Long realCount = stats.get("real");
        
        News.NewsStatus newStatus = fakeCount > realCount 
            ? News.NewsStatus.fake 
            : News.NewsStatus.real;
        
        newsService.updateNewsStatus(newsId, newStatus);
    }

    public List<Comment> getCommentsByUser(String user) {
        return commentRepository.findByUserOrderByTimeDesc(user);
    }

    public List<Comment> getRecentCommentsByUser(String user, int limit) {
        List<Comment> comments = commentRepository.findByUserOrderByTimeDesc(user);
        return comments.stream().limit(limit).toList();
    }

    public Map<String, Object> getUserStats(String user) {
        List<Comment> comments = commentRepository.findByUserOrderByTimeDesc(user);
        long totalCount = comments.size();
        long realCount = comments.stream().filter(c -> c.getVote() == Comment.VoteType.real).count();
        long fakeCount = comments.stream().filter(c -> c.getVote() == Comment.VoteType.fake).count();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", totalCount);
        stats.put("realCount", realCount);
        stats.put("fakeCount", fakeCount);
        return stats;
    }

    public Page<Comment> getCommentsPage(Long newsId, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        List<Comment> comments = commentRepository.findByNewsIdOrderByTimeDesc(newsId);
        int start = (page - 1) * size;
        int end = Math.min(start + size, comments.size());
        List<Comment> paged = comments.subList(Math.max(0, start), end);
        return new org.springframework.data.domain.PageImpl<>(paged, pageable, comments.size());
    }

    public boolean deleteComment(Long commentId) {
        Optional<Comment> commentOpt = commentRepository.findById(commentId);
        if (commentOpt.isPresent()) {
            Comment comment = commentOpt.get();
            Long newsId = comment.getNewsId();
            commentRepository.delete(comment);
            
            // 删除后重新计算投票并更新新闻状态
            updateNewsStatusByVotes(newsId);
            return true;
        }
        return false;
    }
}

