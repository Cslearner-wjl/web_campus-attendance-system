package com.example.attendance.mapper;

import com.example.attendance.dto.UserQuery;
import com.example.attendance.entity.SysUser;
import com.example.attendance.vo.UserVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysUserMapper {

    SysUser selectByIdWithRole(@Param("id") Long id);

    SysUser selectByUsernameWithRole(@Param("username") String username);

    List<UserVO> selectPage(@Param("query") UserQuery query,
                            @Param("offset") int offset,
                            @Param("limit") int limit);

    long countPage(@Param("query") UserQuery query);

    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);

    int countByStudentNo(@Param("studentNo") String studentNo, @Param("excludeId") Long excludeId);

    int insertUser(SysUser user);

    int updateUser(SysUser user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int updateLastLoginTime(@Param("id") Long id);
}
