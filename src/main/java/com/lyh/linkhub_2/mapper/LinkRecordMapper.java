package com.lyh.linkhub_2.mapper;

import com.lyh.linkhub_2.pojo.LinkRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface LinkRecordMapper {
    List<LinkRecord> selectAll(@Param("params") Map<String, Object> params);

    LinkRecord selectById(Long id);

    int insert(LinkRecord record);

    int update(LinkRecord record);

    int deleteById(Long id);
}
