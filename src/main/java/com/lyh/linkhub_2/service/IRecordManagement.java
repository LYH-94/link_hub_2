package com.lyh.linkhub_2.service;

import com.lyh.linkhub_2.pojo.LinkRecord;
import com.lyh.linkhub_2.pojo.Tag;

import java.util.List;
import java.util.Map;

public interface IRecordManagement {
    List<LinkRecord> getLinkRecord(Map<String, String> allParams);

    List<LinkRecord> postLinkRecord(LinkRecord record);

    List<LinkRecord> putLinkRecord(LinkRecord record);

    List<LinkRecord> deleteLinkRecord(Integer id);

    List<Tag> getAllTags();
}
