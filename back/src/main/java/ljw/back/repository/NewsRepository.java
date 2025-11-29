package ljw.back.repository;

import ljw.back.entity.News;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NewsRepository extends JpaRepository<News, Long> {
    List<News> findByStatus(News.NewsStatus status);
    
    List<News> findByCategory(String category);
    
    List<News> findByStatusAndCategory(News.NewsStatus status, String category);
    
    List<News> findByIsDeletedFalse();
    
    List<News> findByStatusAndIsDeletedFalse(News.NewsStatus status);
    
    List<News> findByCategoryAndIsDeletedFalse(String category);
    
    List<News> findByStatusAndCategoryAndIsDeletedFalse(News.NewsStatus status, String category);
    
    List<News> findBySubmitterId(Long submitterId);
    
    long countBySubmitterIdAndIsDeletedFalse(Long submitterId);
    
    @Query("SELECT DISTINCT n.category FROM News n WHERE n.isDeleted = false ORDER BY n.category")
    List<String> findAllCategories();
    
    @Query("SELECT n FROM News n WHERE n.isDeleted = false AND (" +
           "LOWER(n.topic) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(n.shortDetail) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(n.reporter) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<News> searchByKeyword(@Param("keyword") String keyword);
    
    @Query("SELECT n FROM News n WHERE n.isDeleted = false AND n.status = :status AND (" +
           "LOWER(n.topic) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(n.shortDetail) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(n.reporter) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<News> searchByKeywordAndStatus(@Param("keyword") String keyword, @Param("status") News.NewsStatus status);
}

