package ljw.back.config;

import ljw.back.entity.Comment;
import ljw.back.entity.News;
import ljw.back.entity.User;
import ljw.back.repository.CommentRepository;
import ljw.back.repository.NewsRepository;
import ljw.back.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private NewsRepository newsRepository;
    
    @Autowired
    private CommentRepository commentRepository;
    
    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        // 初始化管理员账号
        initializeAdminUser();
        
        // 检查是否有旧的中文数据，如果有则清空并重新初始化
        long newsCount = newsRepository.count();
        boolean hasChineseData = false;
        
        if (newsCount > 0) {
            // 检查是否有中文新闻（通过检查topic是否包含中文字符）
            List<News> existingNews = newsRepository.findAll();
            for (News news : existingNews) {
                String topic = news.getTopic();
                if (topic != null && containsChinese(topic)) {
                    hasChineseData = true;
                    break;
                }
            }
        }
        
        // 如果数据库为空或包含中文数据，则重新初始化
        if (newsCount == 0 || hasChineseData) {
            if (hasChineseData) {
                System.out.println("Detected Chinese data, clearing old data and reinitializing with English data...");
                // 清空旧数据
                commentRepository.deleteAll();
                newsRepository.deleteAll();
            }
            initializeNews();
            initializeComments();
            System.out.println("✓ News and comments initialized with English data");
        }
    }
    
    // 检查字符串是否包含中文字符
    private boolean containsChinese(String text) {
        if (text == null) return false;
        for (char c : text.toCharArray()) {
            if (c >= 0x4E00 && c <= 0x9FFF) {
                return true; // 中文字符范围
            }
        }
        return false;
    }
    
    private void initializeAdminUser() {
        // 创建第一个管理员账号
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword("admin123"); // 默认密码，实际项目中应该加密
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setEmail("admin@fns.com");
            admin.setProfileImage("https://ui-avatars.com/api/?name=Admin+User&background=277ce7&color=fff&size=200");
            admin.setRole(User.UserRole.ADMIN);
            userRepository.save(admin);
            System.out.println("✓ Admin user created: username=admin, password=admin123");
        }
        
        // 创建第二个管理员账号
        if (!userRepository.existsByUsername("administrator")) {
            User admin2 = new User();
            admin2.setUsername("administrator");
            admin2.setPassword("admin2024"); // 默认密码
            admin2.setFirstName("System");
            admin2.setLastName("Administrator");
            admin2.setEmail("administrator@fns.com");
            admin2.setProfileImage("https://ui-avatars.com/api/?name=System+Administrator&background=277ce7&color=fff&size=200");
            admin2.setRole(User.UserRole.ADMIN);
            userRepository.save(admin2);
            System.out.println("✓ Admin user created: username=administrator, password=admin2024");
        }
        
        // 创建测试用的Member账号
        if (!userRepository.existsByUsername("member")) {
            User member = new User();
            member.setUsername("member");
            member.setPassword("member123");
            member.setFirstName("Test");
            member.setLastName("Member");
            member.setEmail("member@fns.com");
            member.setProfileImage("https://ui-avatars.com/api/?name=Test+Member&background=2bc661&color=fff&size=200");
            member.setRole(User.UserRole.MEMBER);
            userRepository.save(member);
            System.out.println("✓ Member user created: username=member, password=member123");
        }
        
        // 创建测试用的Reader账号
        if (!userRepository.existsByUsername("reader")) {
            User reader = new User();
            reader.setUsername("reader");
            reader.setPassword("reader123");
            reader.setFirstName("Test");
            reader.setLastName("Reader");
            reader.setEmail("reader@fns.com");
            reader.setProfileImage("https://ui-avatars.com/api/?name=Test+Reader&background=999&color=fff&size=200");
            reader.setRole(User.UserRole.READER);
            userRepository.save(reader);
            System.out.println("✓ Reader user created: username=reader, password=reader123");
        }
    }

    private void initializeNews() {
        List<News> mockNews = List.of(
            // Technology - Real News
            createNews(null, "AI Breakthrough: New Model Can Read Human Thoughts", 
                "Scientists claim to have developed AI that can decode brain signals into text.", 
                "Recent research published in Nature shows promising results in brain-computer interfaces. However, the technology is still in early stages and cannot yet read thoughts directly as some media outlets have exaggerated.", 
                News.NewsStatus.real, "Sarah Johnson", "2025-11-28 14:30", 
                "https://picsum.photos/400/240?random=1", "Technology"),
            createNews(null, "New Quantum Computer Solves Problems in Seconds", 
                "Tech company announces breakthrough in quantum computing capabilities.", 
                "Google has indeed made significant progress in quantum computing, with their latest processor showing improved error rates. This is a legitimate scientific advancement reported by major tech publications.", 
                News.NewsStatus.real, "Emily Rodriguez", "2025-11-27 16:45", 
                "https://picsum.photos/400/240?random=2", "Technology"),
            createNews(null, "Major Tech Company Unveils Revolutionary Battery Technology", 
                "New battery promises to charge in minutes and last for weeks.", 
                "A leading technology company has announced a breakthrough in battery technology that could revolutionize mobile devices. The new battery uses advanced materials and has been verified by independent testing laboratories.", 
                News.NewsStatus.real, "David Park", "2025-11-26 10:20", 
                "https://picsum.photos/400/240?random=3", "Technology"),
            createNews(null, "Scientists Develop AI That Can Predict Weather Months in Advance", 
                "New artificial intelligence system claims unprecedented weather forecasting accuracy.", 
                "Researchers at a major university have developed an AI system that can predict weather patterns up to six months in advance with high accuracy. The system uses machine learning and has been validated against historical weather data.", 
                News.NewsStatus.real, "Dr. Robert Chen", "2025-11-25 09:15", 
                "https://picsum.photos/400/240?random=4", "Technology"),
            
            // Technology - Fake News
            createNews(null, "Bitcoin Reaches $1 Million: Fact or Fiction?", 
                "Viral post claims Bitcoin has hit unprecedented price milestone.", 
                "This is completely false. Bitcoin prices remain volatile but have not reached anywhere near $1 million. Financial authorities have issued warnings about cryptocurrency misinformation.", 
                News.NewsStatus.fake, "Michael Chen", "2025-11-28 11:15", 
                "https://picsum.photos/400/240?random=5", "Technology"),
            createNews(null, "New iPhone Can Charge Wirelessly from 100 Feet Away", 
                "Social media claims Apple has developed revolutionary wireless charging technology.", 
                "This claim is false. While wireless charging technology exists, it requires close proximity. No company has developed wireless charging that works from such distances. Apple has not made any such announcement.", 
                News.NewsStatus.fake, "Tech Reporter", "2025-11-27 13:30", 
                "https://picsum.photos/400/240?random=6", "Technology"),
            createNews(null, "Hackers Can Control Your Phone Through WiFi Signals", 
                "Unverified reports claim phones can be hacked through WiFi networks.", 
                "This is misleading information. While WiFi security vulnerabilities exist, they cannot be used to remotely control phones as described. Cybersecurity experts have debunked these exaggerated claims.", 
                News.NewsStatus.fake, "Security Analyst", "2025-11-26 15:45", 
                "https://picsum.photos/400/240?random=7", "Technology"),
            
            // Health - Real News
            createNews(null, "FDA Approves New Alzheimer's Treatment", 
                "Regulatory agency greenlights promising new medication for early-stage patients.", 
                "The FDA has indeed approved a new Alzheimer's treatment after extensive clinical trials. This represents genuine progress in treating neurodegenerative diseases.", 
                News.NewsStatus.real, "Lisa Thompson", "2025-11-28 13:50", 
                "https://picsum.photos/400/240?random=8", "Health"),
            createNews(null, "Breakthrough in Cancer Treatment Shows Promising Results", 
                "New immunotherapy treatment demonstrates significant improvement in patient outcomes.", 
                "Clinical trials for a new cancer immunotherapy treatment have shown promising results, with patients showing improved survival rates. The treatment has been published in peer-reviewed medical journals.", 
                News.NewsStatus.real, "Dr. Maria Garcia", "2025-11-27 11:20", 
                "https://picsum.photos/400/240?random=9", "Health"),
            createNews(null, "New Study Links Exercise to Improved Mental Health", 
                "Research confirms regular physical activity significantly reduces depression and anxiety.", 
                "A comprehensive study involving over 10,000 participants has confirmed that regular exercise significantly improves mental health outcomes. The findings have been published in a leading medical journal.", 
                News.NewsStatus.real, "Dr. Jennifer Lee", "2025-11-26 14:10", 
                "https://picsum.photos/400/240?random=10", "Health"),
            createNews(null, "World Health Organization Approves New Malaria Vaccine", 
                "Global health body endorses vaccine that could save millions of lives.", 
                "The WHO has officially approved a new malaria vaccine after successful trials in multiple countries. This represents a major breakthrough in fighting one of the world's deadliest diseases.", 
                News.NewsStatus.real, "Dr. James Wilson", "2025-11-25 10:30", 
                "https://picsum.photos/400/240?random=11", "Health"),
            
            // Health - Fake News
            createNews(null, "Miracle Drug Cures All Cancers Overnight", 
                "Social media claims new treatment eliminates cancer completely.", 
                "This is dangerous misinformation. While cancer research continues to advance, no single drug can cure all types of cancer. Medical experts strongly advise against believing such claims.", 
                News.NewsStatus.fake, "Dr. James Wilson", "2025-11-28 09:20", 
                "https://picsum.photos/400/240?random=12", "Health"),
            createNews(null, "5G Towers Cause COVID-19 Spread", 
                "Conspiracy theory links 5G technology to pandemic.", 
                "This has been thoroughly debunked by scientists worldwide. 5G technology uses radio waves that cannot cause viral infections. The WHO and multiple health organizations have confirmed this.", 
                News.NewsStatus.fake, "David Park", "2025-11-27 10:10", 
                "https://picsum.photos/400/240?random=13", "Health"),
            createNews(null, "Drinking Water from Plastic Bottles Causes Cancer", 
                "Unverified claims suggest plastic bottles release cancer-causing chemicals.", 
                "This is misleading. While some studies have raised concerns about certain chemicals in plastics, the evidence does not support the claim that drinking from plastic bottles causes cancer. Health authorities maintain that properly manufactured plastic bottles are safe.", 
                News.NewsStatus.fake, "Health Reporter", "2025-11-26 12:00", 
                "https://picsum.photos/400/240?random=14", "Health"),
            
            // Politics - Real News
            createNews(null, "New Climate Agreement Signed by 50 Nations", 
                "International summit results in major environmental protection commitments.", 
                "This is accurate. Representatives from 50 countries signed a new climate accord at the recent global summit, committing to reduce emissions by 2030.", 
                News.NewsStatus.real, "Anna Williams", "2025-11-28 12:00", 
                "https://picsum.photos/400/240?random=15", "Politics"),
            createNews(null, "Parliament Approves New Education Reform Bill", 
                "Legislative body passes comprehensive education system overhaul.", 
                "The parliament has officially approved a major education reform bill that will restructure the national education system. The bill received bipartisan support and has been signed into law.", 
                News.NewsStatus.real, "Robert Martinez", "2025-11-27 15:30", 
                "https://picsum.photos/400/240?random=16", "Politics"),
            createNews(null, "International Trade Agreement Reached Between Major Economies", 
                "Trade representatives announce breakthrough in negotiations.", 
                "After months of negotiations, major economies have reached a comprehensive trade agreement that will reduce tariffs and promote economic cooperation. The agreement has been verified by official sources.", 
                News.NewsStatus.real, "Thomas Brown", "2025-11-26 11:45", 
                "https://picsum.photos/400/240?random=17", "Politics"),
            
            // Politics - Fake News
            createNews(null, "President Announces Universal Basic Income Program", 
                "Government to provide monthly payments to all citizens starting next year.", 
                "While UBI has been discussed in policy circles, no such nationwide program has been officially announced. This appears to be speculation or misinformation.", 
                News.NewsStatus.fake, "Robert Martinez", "2025-11-28 15:30", 
                "https://picsum.photos/400/240?random=18", "Politics"),
            createNews(null, "Election Results Hacked by Foreign Powers", 
                "Unverified claims of election interference spread online.", 
                "Election security officials have investigated and found no evidence of foreign hacking. This claim has been debunked by multiple cybersecurity experts.", 
                News.NewsStatus.fake, "Thomas Brown", "2025-11-27 18:25", 
                "https://picsum.photos/400/240?random=19", "Politics"),
            
            // Science - Real News
            createNews(null, "New Exoplanet Discovered in Habitable Zone", 
                "Astronomers identify Earth-like planet 120 light-years away.", 
                "This is true. The James Webb Space Telescope has confirmed the discovery of a potentially habitable exoplanet, marking an important milestone in space exploration.", 
                News.NewsStatus.real, "Kevin Lee", "2025-11-28 14:15", 
                "https://picsum.photos/400/240?random=20", "Science"),
            createNews(null, "Scientists Discover New Species in Deep Ocean", 
                "Marine biologists identify previously unknown deep-sea creatures.", 
                "A team of marine biologists has discovered several new species during a deep-sea exploration mission. The findings have been published in a leading scientific journal.", 
                News.NewsStatus.real, "Dr. Maria Garcia", "2025-11-27 09:40", 
                "https://picsum.photos/400/240?random=21", "Science"),
            createNews(null, "Breakthrough in Fusion Energy Achieves Net Positive Output", 
                "Scientists report successful fusion reaction that produces more energy than consumed.", 
                "A major research facility has achieved a significant milestone in fusion energy research, producing more energy than was consumed in the reaction. This represents a crucial step toward practical fusion power.", 
                News.NewsStatus.real, "Dr. Robert Chen", "2025-11-26 16:20", 
                "https://picsum.photos/400/240?random=22", "Science"),
            
            // Science - Fake News
            createNews(null, "Scientists Discover Life on Mars", 
                "NASA mission finds evidence of microbial organisms on red planet.", 
                "While NASA has found interesting organic compounds on Mars, no definitive proof of life has been discovered yet. This claim exaggerates current findings.", 
                News.NewsStatus.fake, "Dr. Maria Garcia", "2025-11-28 11:40", 
                "https://picsum.photos/400/240?random=23", "Science"),
            createNews(null, "Time Travel Machine Invented by University Student", 
                "Viral video claims breakthrough in temporal physics.", 
                "This is completely false. Time travel remains theoretical, and no such device has been created. The video appears to be a hoax or science fiction content.", 
                News.NewsStatus.fake, "Jennifer Kim", "2025-11-27 16:50", 
                "https://picsum.photos/400/240?random=24", "Science"),
            
            // Business - Real News
            createNews(null, "Tech Giant Announces Major Investment in Renewable Energy", 
                "Company commits $10 billion to solar and wind projects.", 
                "This is accurate. A leading technology company has publicly announced a massive investment in renewable energy infrastructure over the next decade.", 
                News.NewsStatus.real, "Rachel Green", "2025-11-28 13:20", 
                "https://picsum.photos/400/240?random=25", "Business"),
            createNews(null, "Major Retailer Expands Operations to 50 New Locations", 
                "Company announces significant expansion plan for next year.", 
                "A major retail chain has officially announced plans to open 50 new stores across the country. The expansion has been confirmed by company executives and local authorities.", 
                News.NewsStatus.real, "Mark Anderson", "2025-11-27 10:15", 
                "https://picsum.photos/400/240?random=26", "Business"),
            createNews(null, "Stock Market Reaches All-Time High", 
                "Major indices close at record levels amid economic optimism.", 
                "Stock markets have reached new all-time highs, with major indices closing at record levels. This has been verified by financial data and market reports.", 
                News.NewsStatus.real, "Daniel White", "2025-11-26 14:30", 
                "https://picsum.photos/400/240?random=27", "Business"),
            
            // Business - Fake News
            createNews(null, "Major Bank Collapse Causes Global Financial Crisis", 
                "Rumors spread about banking system failure.", 
                "Financial regulators have confirmed that major banks remain stable. This appears to be fear-mongering misinformation designed to cause panic.", 
                News.NewsStatus.fake, "Mark Anderson", "2025-11-28 09:30", 
                "https://picsum.photos/400/240?random=28", "Business"),
            createNews(null, "Stock Market Crashes: All Investments Lost", 
                "False alarm about complete market collapse.", 
                "While markets experience volatility, there has been no complete crash. This claim is exaggerated and misleading to investors.", 
                News.NewsStatus.fake, "Daniel White", "2025-11-27 10:05", 
                "https://picsum.photos/400/240?random=29", "Business"),
            
            // Entertainment - Real News
            createNews(null, "Award-Winning Film Breaks Box Office Records", 
                "New movie becomes highest-grossing film of the year.", 
                "This is accurate. Industry reports confirm that the film has indeed set new box office records, surpassing previous benchmarks.", 
                News.NewsStatus.real, "Chris Moore", "2025-11-28 12:45", 
                "https://picsum.photos/400/240?random=30", "Entertainment"),
            createNews(null, "Popular Streaming Service Launches Original Content Series", 
                "Platform announces major investment in original programming.", 
                "A leading streaming service has officially launched a new original content series with significant investment. The launch has been confirmed by the company and industry sources.", 
                News.NewsStatus.real, "Amanda Taylor", "2025-11-27 14:20", 
                "https://picsum.photos/400/240?random=31", "Entertainment"),
            
            // Entertainment - Fake News
            createNews(null, "Famous Actor Announces Retirement from Acting", 
                "Celebrity claims to be leaving entertainment industry permanently.", 
                "The actor in question has made no such announcement. This appears to be fabricated news spread on social media.", 
                News.NewsStatus.fake, "Amanda Taylor", "2025-11-28 17:10", 
                "https://picsum.photos/400/240?random=32", "Entertainment"),
            createNews(null, "Music Streaming Service Hacked: Millions of Accounts Compromised", 
                "Unverified reports of massive data breach.", 
                "The company has investigated and found no evidence of a breach. This appears to be a false alarm or phishing attempt to steal user credentials.", 
                News.NewsStatus.fake, "Nicole Davis", "2025-11-27 15:20", 
                "https://picsum.photos/400/240?random=33", "Entertainment"),
            
            // Transportation - Real News
            createNews(null, "New High-Speed Rail Line Connects Major Cities", 
                "Infrastructure project reduces travel time significantly.", 
                "This is true. A new high-speed rail line has officially opened, connecting major metropolitan areas and cutting travel time in half.", 
                News.NewsStatus.real, "Michelle Adams", "2025-11-28 14:00", 
                "https://picsum.photos/400/240?random=34", "Transportation"),
            createNews(null, "Electric Vehicle Sales Surge to Record High", 
                "EV market sees unprecedented growth as adoption accelerates.", 
                "Electric vehicle sales have reached record levels this quarter, with major manufacturers reporting strong demand. Industry analysts confirm this trend.", 
                News.NewsStatus.real, "Ryan Clark", "2025-11-27 11:25", 
                "https://picsum.photos/400/240?random=35", "Transportation"),
            
            // Transportation - Fake News
            createNews(null, "Flying Cars Approved for Public Use", 
                "Regulatory agency greenlights personal aircraft vehicles.", 
                "While flying car prototypes exist, they have not been approved for general public use. This claim is premature and misleading.", 
                News.NewsStatus.fake, "Ryan Clark", "2025-11-28 11:30", 
                "https://picsum.photos/400/240?random=36", "Transportation"),
            createNews(null, "Major Airline Grounds All Flights Due to Safety Concerns", 
                "Rumors claim airline has suspended operations.", 
                "This is false. The airline in question continues normal operations. Aviation authorities have confirmed there are no widespread safety issues.", 
                News.NewsStatus.fake, "Transport Reporter", "2025-11-27 13:15", 
                "https://picsum.photos/400/240?random=37", "Transportation"),
            
            // Society - Real News
            createNews(null, "City Council Approves Affordable Housing Initiative", 
                "New program aims to provide housing for low-income families.", 
                "The city council has officially approved a comprehensive affordable housing initiative. The program has been funded and will begin implementation next month.", 
                News.NewsStatus.real, "Sarah Johnson", "2025-11-28 10:00", 
                "https://picsum.photos/400/240?random=38", "Society"),
            createNews(null, "Local Community Raises Funds for Disaster Relief", 
                "Residents organize successful fundraising campaign for affected families.", 
                "A local community has successfully raised significant funds for disaster relief efforts. The campaign has been verified and funds have been distributed to affected families.", 
                News.NewsStatus.real, "Community Reporter", "2025-11-27 16:00", 
                "https://picsum.photos/400/240?random=39", "Society"),
            
            // Society - Fake News
            createNews(null, "Government Announces Free Money for All Citizens", 
                "False claim about universal cash distribution program.", 
                "This is completely false. No such program has been announced. Government officials have issued warnings about this misinformation.", 
                News.NewsStatus.fake, "Social Media", "2025-11-28 08:00", 
                "https://picsum.photos/400/240?random=40", "Society")
        );
        
        newsRepository.saveAll(mockNews);
    }

    private News createNews(Long id, String topic, String shortDetail, String detail, 
                           News.NewsStatus status, String reporter, String timeStr, 
                           String imgUrl, String category) {
        News news = new News();
        // ID由数据库自动生成，不手动设置
        news.setTopic(topic);
        news.setShortDetail(shortDetail);
        news.setDetail(detail);
        news.setStatus(status);
        news.setReporter(reporter);
        // 解析时间字符串
        try {
            String[] parts = timeStr.split(" ");
            String[] dateParts = parts[0].split("-");
            String[] timeParts = parts[1].split(":");
            news.setTime(LocalDateTime.of(
                Integer.parseInt(dateParts[0]),
                Integer.parseInt(dateParts[1]),
                Integer.parseInt(dateParts[2]),
                Integer.parseInt(timeParts[0]),
                Integer.parseInt(timeParts[1])
            ));
        } catch (Exception e) {
            news.setTime(LocalDateTime.now());
        }
        news.setImgUrl(imgUrl);
        news.setCategory(category);
        news.setIsDeleted(false);
        return news;
    }

    private void initializeComments() {
        // 需要先保存新闻才能获取ID，所以这里先查询已保存的新闻
        List<News> savedNews = newsRepository.findAll();
        if (savedNews.isEmpty()) {
            return;
        }
        
        // 为多条新闻添加评论，确保有足够的测试数据
        List<Comment> presetComments = List.of(
            // Comments for first news (AI Breakthrough)
            createComment(null, savedNews.get(0).getId(), "TechEnthusiast", Comment.VoteType.real, 
                "This research is legitimate. I've read the Nature paper and the findings are promising but preliminary.", "", "2025-11-28 15:30"),
            createComment(null, savedNews.get(0).getId(), "SkepticUser", Comment.VoteType.fake, 
                "The media is exaggerating this. The technology is nowhere near as advanced as claimed.", "", "2025-11-28 14:45"),
            
            // Comments for Bitcoin news (fake)
            createComment(null, savedNews.get(4).getId(), "CryptoExpert", Comment.VoteType.fake, 
                "This is completely false. Bitcoin is nowhere near $1 million. Current price is around $60k.", "", "2025-11-28 12:20"),
            createComment(null, savedNews.get(4).getId(), "Investor123", Comment.VoteType.fake, 
                "Fake news. I check crypto prices daily and this is not true.", "", "2025-11-28 11:30"),
            
            // Comments for Quantum Computer (real)
            createComment(null, savedNews.get(1).getId(), "QuantumPhysicist", Comment.VoteType.real, 
                "Google's quantum computing progress is well-documented. This is accurate reporting.", "", "2025-11-27 17:00"),
            createComment(null, savedNews.get(1).getId(), "ScienceFan", Comment.VoteType.real, 
                "Verified by multiple tech publications. This is real news.", "https://picsum.photos/seed/quantum/120/80", "2025-11-27 16:30"),
            
            // Comments for Miracle Drug (fake)
            createComment(null, savedNews.get(11).getId(), "MedicalDoctor", Comment.VoteType.fake, 
                "This is dangerous misinformation. No single drug can cure all cancers. Please verify with medical professionals.", "", "2025-11-28 10:00"),
            createComment(null, savedNews.get(11).getId(), "HealthAdvocate", Comment.VoteType.fake, 
                "Completely false. Cancer treatment is complex and requires multiple approaches.", "", "2025-11-28 09:15"),
            
            // Comments for FDA Alzheimer's Treatment (real)
            createComment(null, savedNews.get(7).getId(), "MedicalResearcher", Comment.VoteType.real, 
                "This is accurate. The FDA approval was announced last week and is legitimate.", "", "2025-11-28 14:20"),
            createComment(null, savedNews.get(7).getId(), "PatientAdvocate", Comment.VoteType.real, 
                "Verified news. This is a real breakthrough for Alzheimer's patients.", "", "2025-11-28 13:45"),
            
            // Comments for Climate Agreement (real)
            createComment(null, savedNews.get(14).getId(), "Environmentalist", Comment.VoteType.real, 
                "This is true. The climate summit did result in a new agreement signed by 50 nations.", "", "2025-11-28 13:00"),
            createComment(null, savedNews.get(14).getId(), "ClimateActivist", Comment.VoteType.real, 
                "Verified by official sources. This is legitimate environmental news.", "", "2025-11-28 12:30"),
            
            // Comments for Exoplanet Discovery (real)
            createComment(null, savedNews.get(19).getId(), "Astronomer", Comment.VoteType.real, 
                "This is accurate. The James Webb Telescope discovery was confirmed by NASA.", "", "2025-11-28 15:00"),
            createComment(null, savedNews.get(19).getId(), "SpaceEnthusiast", Comment.VoteType.real, 
                "Real news. The exoplanet discovery is a major scientific achievement.", "", "2025-11-28 14:30"),
            
            // Comments for Time Travel Machine (fake)
            createComment(null, savedNews.get(23).getId(), "PhysicsProfessor", Comment.VoteType.fake, 
                "This is completely false. Time travel remains theoretical and no such device exists.", "", "2025-11-27 17:30"),
            createComment(null, savedNews.get(23).getId(), "ScienceSkeptic", Comment.VoteType.fake, 
                "Fake news. The video is clearly a hoax or science fiction content.", "", "2025-11-27 17:00")
        );
        
        commentRepository.saveAll(presetComments);
    }

    private Comment createComment(Long id, Long newsId, String user, Comment.VoteType vote, 
                                 String comment, String imageUrl, String timeStr) {
        Comment c = new Comment();
        // ID由数据库自动生成，不手动设置
        c.setNewsId(newsId);
        c.setUser(user);
        c.setVote(vote);
        c.setComment(comment);
        c.setImageUrl(imageUrl);
        try {
            String[] parts = timeStr.split(" ");
            String[] dateParts = parts[0].split("-");
            String[] timeParts = parts[1].split(":");
            c.setTime(LocalDateTime.of(
                Integer.parseInt(dateParts[0]),
                Integer.parseInt(dateParts[1]),
                Integer.parseInt(dateParts[2]),
                Integer.parseInt(timeParts[0]),
                Integer.parseInt(timeParts[1])
            ));
        } catch (Exception e) {
            c.setTime(LocalDateTime.now());
        }
        return c;
    }
}

