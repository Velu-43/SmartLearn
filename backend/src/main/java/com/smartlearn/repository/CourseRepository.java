package com.smartlearn.repository;
import com.smartlearn.entity.Course;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructorEmail(String email);
    @Query("select c from Course c where lower(c.title) like lower(concat('%', :q, '%')) "
         + "and (:cat is null or c.category.id = :cat) order by c.id desc")
    List<Course> search(@Param("q") String q, @Param("cat") Long categoryId);
}
