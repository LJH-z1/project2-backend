package ljw.back.service;

import ljw.back.entity.News;
import ljw.back.repository.NewsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NewsService {
    @Autowired
    private NewsRepository newsRepository;

    @Autowired
    private ImageStorageService imageStorageService;

    public List<News> getAllNews() {
        return newsRepository.findAll();
    }

    public Optional<News> getNewsById(Long id) {
        Optional<News> newsOpt = newsRepository.findById(id);
        // 如果新闻被删除，只有管理员可以看到（这里暂时返回，前端可以处理）
        return newsOpt;
    }

    public List<News> getFilteredNews(String filterType, String category) {
        if ("all".equals(filterType) || filterType == null) {
            if (category == null || "all".equals(category)) {
                return newsRepository.findByIsDeletedFalse();
            } else {
                return newsRepository.findByCategoryAndIsDeletedFalse(category);
            }
        } else {
            News.NewsStatus status = "fake".equals(filterType) 
                ? News.NewsStatus.fake 
                : News.NewsStatus.real;
            
            if (category == null || "all".equals(category)) {
                return newsRepository.findByStatusAndIsDeletedFalse(status);
            } else {
                return newsRepository.findByStatusAndCategoryAndIsDeletedFalse(status, category);
            }
        }
    }

    public List<News> searchNews(String keyword, String filterType) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getFilteredNews(filterType, "all");
        }
        
        if ("all".equals(filterType) || filterType == null) {
            return newsRepository.searchByKeyword(keyword.trim());
        } else {
            News.NewsStatus status = "fake".equals(filterType) 
                ? News.NewsStatus.fake 
                : News.NewsStatus.real;
            return newsRepository.searchByKeywordAndStatus(keyword.trim(), status);
        }
    }

    public News createNews(String topic, String shortDetail, String detail, 
                          String reporter, String imgUrl, String category, Long submitterId) {
        News news = new News();
        news.setTopic(topic);
        news.setShortDetail(shortDetail);
        news.setDetail(detail);
        news.setReporter(reporter);
        String persistedImage = imageStorageService.storeImageIfNeeded(imgUrl, "news");
        news.setImgUrl(persistedImage);
        news.setCategory(category);
        news.setSubmitterId(submitterId);
        news.setStatus(News.NewsStatus.real); // 初始状态，根据投票动态更新
        news.setIsDeleted(false);
        return newsRepository.save(news);
    }

    public boolean deleteNews(Long newsId) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setIsDeleted(true);
            newsRepository.save(news);
            return true;
        }
        return false;
    }

    public List<String> getAllCategories() {
        return newsRepository.findAllCategories();
    }

    public News updateNewsStatus(Long newsId, News.NewsStatus status) {
        Optional<News> newsOpt = newsRepository.findById(newsId);
        if (newsOpt.isPresent()) {
            News news = newsOpt.get();
            news.setStatus(status);
            return newsRepository.save(news);
        }
        return null;
    }

    public Page<News> getNewsPage(String filterType, String category, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size);
        List<News> filtered = getFilteredNews(filterType, category);
        // 由于需要自定义筛选，这里先获取全部再分页
        // 实际项目中可以使用Specification进行动态查询
        int start = (page - 1) * size;
        int end = Math.min(start + size, filtered.size());
        List<News> paged = filtered.subList(Math.max(0, start), end);
        return new org.springframework.data.domain.PageImpl<>(paged, pageable, filtered.size());
    }
}

