package com.lyh.linkhub_2.mapper;

import com.lyh.linkhub_2.pojo.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TagMapper {
    Tag selectByName(@Param("name") String name);

    List<Tag> selectByIds(@Param("ids") List<Long> ids);

    List<Tag> selectAll();

    int insert(Tag tag);

    int deleteUnusedTags();
}
