package ljw.back.controller;

import ljw.back.entity.News;
import ljw.back.service.NewsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/news")
@CrossOrigin(origins = "*")
public class NewsController {
    @Autowired
    private NewsService newsService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getNews(
            @RequestParam(required = false, defaultValue = "all") String filterType,
            @RequestParam(required = false, defaultValue = "all") String category,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int perPage) {
        
        List<News> filtered = newsService.getFilteredNews(filterType, category);
        
        // 手动分页
        int start = (page - 1) * perPage;
        int end = Math.min(start + perPage, filtered.size());
        List<News> pagedData = filtered.subList(Math.max(0, start), end);
        
        int totalPages = (int) Math.ceil((double) filtered.size() / perPage);
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", pagedData);
        result.put("total", filtered.size());
        result.put("page", page);
        result.put("perPage", perPage);
        result.put("totalPages", totalPages);
        
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<News> getNewsById(@PathVariable Long id) {
        Optional<News> news = newsService.getNewsById(id);
        return news.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(newsService.getAllCategories());
    }

    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchNews(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "all") String filterType,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int perPage) {
        
        List<News> results = newsService.searchNews(keyword, filterType);
        
        // 手动分页
        int start = (page - 1) * perPage;
        int end = Math.min(start + perPage, results.size());
        List<News> pagedData = results.subList(Math.max(0, start), end);
        
        int totalPages = (int) Math.ceil((double) results.size() / perPage);
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", pagedData);
        result.put("total", results.size());
        result.put("page", page);
        result.put("perPage", perPage);
        result.put("totalPages", totalPages);
        
        return ResponseEntity.ok(result);
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createNews(@RequestBody Map<String, Object> request) {
        String topic = request.get("topic").toString();
        String shortDetail = request.get("shortDetail").toString();
        String detail = request.get("detail").toString();
        String reporter = request.get("reporter").toString();
        String imgUrl = request.get("imgUrl") != null ? request.get("imgUrl").toString() : "";
        String category = request.get("category") != null ? request.get("category").toString() : "General";
        Long submitterId = Long.valueOf(request.get("submitterId").toString());
        
        News news = newsService.createNews(topic, shortDetail, detail, reporter, imgUrl, category, submitterId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "新闻提交成功");
        result.put("news", news);
        
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteNews(@PathVariable Long id) {
        boolean deleted = newsService.deleteNews(id);
        Map<String, Object> result = new HashMap<>();
        if (deleted) {
            result.put("success", true);
            result.put("message", "新闻已删除");
        } else {
            result.put("success", false);
            result.put("message", "新闻不存在");
        }
        return ResponseEntity.ok(result);
    }
}

