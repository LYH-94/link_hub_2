package com.lyh.linkhub_2.service;

import com.lyh.linkhub_2.mapper.LinkRecordMapper;
import com.lyh.linkhub_2.mapper.LinkRecordTagMapper;
import com.lyh.linkhub_2.mapper.TagMapper;
import com.lyh.linkhub_2.pojo.LinkRecord;
import com.lyh.linkhub_2.pojo.LinkRecordTag;
import com.lyh.linkhub_2.pojo.Tag;
import com.lyh.linkhub_2.util.SHA256Util;
import org.springframework.stereotype.Service;

import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecordManagement implements IRecordManagement {
    private final LinkRecordMapper linkRecordMapper;
    private final TagMapper tagMapper;
    private final LinkRecordTagMapper linkRecordTagMapper;

    public RecordManagement(LinkRecordMapper linkRecordMapper, TagMapper tagMapper, LinkRecordTagMapper linkRecordTagMapper) {
        this.linkRecordMapper = linkRecordMapper;
        this.tagMapper = tagMapper;
        this.linkRecordTagMapper = linkRecordTagMapper;
    }

    @Override
    public List<LinkRecord> getLinkRecord(Map<String, String> allParams) {
        Map<String, Object> params = new HashMap<>();
        String filterTag = allParams.getOrDefault("filterTag", "");
        String sortDirection = allParams.getOrDefault("sortDirection", "desc");
        int page = Integer.parseInt(allParams.getOrDefault("page", "1"));
        int pageSize = 10;

        params.put("filterTag", filterTag);
        params.put("sortDirection", sortDirection);
        params.put("pageSize", pageSize);
        params.put("offset", (page - 1) * pageSize);

        return linkRecordMapper.selectAll(params);
    }

    @Override
    public List<LinkRecord> postLinkRecord(LinkRecord record) {
        try {
            record.setUrlHash(SHA256Util.hash(record.getUrl()));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
        record.setCreatedAt(LocalDateTime.now());
        record.setLastEditedTime(LocalDateTime.now());

        linkRecordMapper.insert(record);

        handleTags(record.getId(), record.getTag());

        cleanupUnusedTags();

        return getLinkRecord(Map.of("page", "1", "sortDirection", "desc"));
    }

    @Override
    public List<LinkRecord> putLinkRecord(LinkRecord record) {
        LinkRecord existing = linkRecordMapper.selectById(record.getId());
        if (existing == null) {
            return Collections.emptyList();
        }

        if (record.getUrl() != null && !record.getUrl().equals(existing.getUrl())) {
            try {
                record.setUrlHash(SHA256Util.hash(record.getUrl()));
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("SHA-256 algorithm not available", e);
            }
        }

        record.setLastEditedTime(LocalDateTime.now());
        linkRecordMapper.update(record);

        handleTags(record.getId(), record.getTag());

        cleanupUnusedTags();

        return getLinkRecord(Map.of("page", "1", "sortDirection", "desc"));
    }

    @Override
    public List<LinkRecord> deleteLinkRecord(Integer id) {
        linkRecordTagMapper.deleteByLinkRecordId(id.longValue());
        linkRecordMapper.deleteById(id.longValue());

        cleanupUnusedTags();

        return getLinkRecord(Map.of("page", "1", "sortDirection", "desc"));
    }

    @Override
    public List<Tag> getAllTags() {
        return tagMapper.selectAll();
    }

    private void handleTags(Long linkRecordId, String tag) {
        if (tag == null || tag.isEmpty()) {
            return;
        }

        List<String> tagNames = Arrays.stream(tag.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();

        List<Long> tagIds = new ArrayList<>();
        for (String tagName : tagNames) {
            Tag existingTag = tagMapper.selectByName(tagName);
            if (existingTag == null) {
                Tag newTag = new Tag();
                newTag.setName(tagName);
                tagMapper.insert(newTag);
                tagIds.add(newTag.getId());
            } else {
                tagIds.add(existingTag.getId());
            }
        }

        linkRecordTagMapper.deleteByLinkRecordId(linkRecordId);

        List<LinkRecordTag> relations = tagIds.stream()
                .map(tagId -> {
                    LinkRecordTag lrt = new LinkRecordTag();
                    lrt.setLinkRecordId(linkRecordId);
                    lrt.setTagId(tagId);
                    return lrt;
                })
                .toList();

        if (!relations.isEmpty()) {
            linkRecordTagMapper.insertBatch(relations);
        }
    }

    private void cleanupUnusedTags() {
        tagMapper.deleteUnusedTags();
    }
}
