package ljw.back.repository;

import ljw.back.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByNewsIdOrderByTimeDesc(Long newsId);
    
    List<Comment> findByUserOrderByTimeDesc(String user);
    
    long countByUser(String user);
    
    long countByUserAndVote(String user, Comment.VoteType vote);
    
    @Query("SELECT COUNT(c) FROM Comment c WHERE c.newsId = :newsId AND c.vote = :vote")
    Long countByNewsIdAndVote(@Param("newsId") Long newsId, @Param("vote") Comment.VoteType vote);
    
    @Query("SELECT c FROM Comment c WHERE c.user = :user ORDER BY c.time DESC")
    List<Comment> findRecentByUser(@Param("user") String user);
}

