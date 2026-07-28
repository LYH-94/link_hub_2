package com.lyh.linkhub_2.mapper;

import com.lyh.linkhub_2.pojo.LinkRecordTag;
import com.lyh.linkhub_2.pojo.Tag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LinkRecordTagMapper {
    List<Tag> selectTagsByLinkRecordId(@Param("linkRecordId") Long linkRecordId);

    int insertBatch(@Param("list") List<LinkRecordTag> list);

    int deleteByLinkRecordId(@Param("linkRecordId") Long linkRecordId);
}
