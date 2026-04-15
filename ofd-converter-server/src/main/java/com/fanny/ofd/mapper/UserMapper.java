package com.fanny.ofd.mapper;

import com.fanny.ofd.entity.User;
import com.fanny.ofd.vo.admin.AdminUserVO;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserMapper {

  User selectById(@Param("id") Long id);

  User selectByUsername(@Param("username") String username);

  User selectByEmail(@Param("email") String email);

  int insert(User user);

  int updateProfileById(@Param("id") Long id, @Param("nickname") String nickname, @Param("email") String email);

  int updatePasswordById(@Param("id") Long id, @Param("password") String password);

  Long countByAdminCondition(
    @Param("keyword") String keyword,
    @Param("status") String status,
    @Param("role") String role
  );

  List<AdminUserVO> selectByAdminCondition(
    @Param("keyword") String keyword,
    @Param("status") String status,
    @Param("role") String role,
    @Param("offset") Integer offset,
    @Param("pageSize") Integer pageSize
  );

  int updateStatusById(@Param("id") Long id, @Param("status") String status);

  int markDeletedById(@Param("id") Long id);
}
