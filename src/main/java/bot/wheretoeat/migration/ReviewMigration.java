package bot.wheretoeat.migration;

import bot.wheretoeat.config.HibernateUtil;
import bot.wheretoeat.model.Review;
import bot.wheretoeat.repository.HibernateReviewRepository;
import bot.wheretoeat.repository.InFileReviewRepository;
import bot.wheretoeat.repository.ReviewRepository;

import java.util.List;

public class ReviewMigration {

    public static void main(String[] args) {

        InFileReviewRepository jsonRepository = new InFileReviewRepository();

        ReviewRepository databaseRepository = new HibernateReviewRepository();

        List<Review> reviews = jsonRepository.findAll();

        int migrated = 0;
        int skipped = 0;

        try {
            for (Review review : reviews) {

                if (databaseRepository.findById(review.getId()) != null) {
                    skipped++;
                    continue;
                }

                databaseRepository.save(review);
                migrated++;
            }

            System.out.println("Перенос отзывов завершён.");
            System.out.println("Всего в JSON: " + reviews.size());
            System.out.println("Перенесено: " + migrated);
            System.out.println("Пропущено (уже есть в БД): " + skipped);

        } finally {
            HibernateUtil.shutdown();
        }
    }
}
