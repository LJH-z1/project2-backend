package ljw.back.controller;

import ljw.back.entity.Comment;
import ljw.back.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*")
public class CommentController {
    @Autowired
    private CommentService commentService;

    @GetMapping("/news/{newsId}")
    public ResponseEntity<Map<String, Object>> getCommentsByNewsId(
            @PathVariable Long newsId,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "5") int perPage) {
        
        List<Comment> allComments = commentService.getCommentsByNewsId(newsId);
        
        // 手动分页
        int start = (page - 1) * perPage;
        int end = Math.min(start + perPage, allComments.size());
        List<Comment> pagedComments = allComments.subList(Math.max(0, start), end);
        
        int totalPages = (int) Math.ceil((double) allComments.size() / perPage);
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", pagedComments);
        result.put("total", allComments.size());
        result.put("page", page);
        result.put("perPage", perPage);
        result.put("totalPages", totalPages);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Comment> addComment(@RequestBody Map<String, Object> request) {
        Long newsId = Long.valueOf(request.get("newsId").toString());
        String user = request.get("user").toString();
        String voteStr = request.get("vote").toString();
        String comment = request.get("comment") != null ? request.get("comment").toString() : "";
        String imageUrl = request.get("imageUrl") != null ? request.get("imageUrl").toString() : "";
        
        Comment.VoteType vote = "fake".equals(voteStr) 
            ? Comment.VoteType.fake 
            : Comment.VoteType.real;
        
        Comment newComment = commentService.addComment(newsId, user, vote, comment, imageUrl);
        return ResponseEntity.ok(newComment);
    }

    @GetMapping("/news/{newsId}/stats")
    public ResponseEntity<Map<String, Long>> getVoteStats(@PathVariable Long newsId) {
        return ResponseEntity.ok(commentService.getVoteStats(newsId));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<Map<String, Object>> getUserComments(
            @PathVariable String username,
            @RequestParam(required = false, defaultValue = "5") int limit) {
        
        List<Comment> recentComments = commentService.getRecentCommentsByUser(username, limit);
        Map<String, Object> stats = commentService.getUserStats(username);
        
        Map<String, Object> result = new HashMap<>();
        result.put("stats", stats);
        result.put("recentComments", recentComments);
        
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteComment(@PathVariable Long id) {
        boolean deleted = commentService.deleteComment(id);
        Map<String, Object> result = new HashMap<>();
        if (deleted) {
            result.put("success", true);
            result.put("message", "评论已删除，投票已重新计算");
        } else {
            result.put("success", false);
            result.put("message", "评论不存在");
        }
        return ResponseEntity.ok(result);
    }
}

