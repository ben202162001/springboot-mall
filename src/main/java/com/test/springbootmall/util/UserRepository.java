package com.test.springbootmall.util;
import com.test.springbootmall.model.UserForHibernate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;

public interface UserRepository extends JpaRepository<UserForHibernate, Integer>{
    UserForHibernate findByPhoneNumber(String phoneNumber);
    boolean existsByPhoneNumber(String phoneNumber);

    @Modifying
    @Query("update UserForHibernate u set u.userName = :userName, u.editTime = :editTime where u.userId = :userId")
    int renameMember(@Param("userId") int userId, @Param("userName") String userName, @Param("editTime") Date editTime);

    @Modifying
    @Query("delete from UserForHibernate u where u.userId = :userId")
    int deleteMember(@Param("userId") int userId);
}
