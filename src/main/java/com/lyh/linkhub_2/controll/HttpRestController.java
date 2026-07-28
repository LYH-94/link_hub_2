package com.lyh.linkhub_2.controll;

import com.lyh.linkhub_2.pojo.LinkRecord;
import com.lyh.linkhub_2.pojo.Tag;
import com.lyh.linkhub_2.service.IRecordManagement;
import com.lyh.linkhub_2.util.URLUtil;
import com.lyh.linkhub_2.mapper.LinkRecordTagMapper;
import com.lyh.linkhub_2.mapper.TagMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/")
public class HttpRestController {
    private final IRecordManagement recordManagement;
    private final URLUtil urlUtil;
    private final LinkRecordTagMapper linkRecordTagMapper;
    private final TagMapper tagMapper;

    public HttpRestController(IRecordManagement recordManagement, URLUtil urlUtil, LinkRecordTagMapper linkRecordTagMapper, TagMapper tagMapper) {
        this.recordManagement = recordManagement;
        this.urlUtil = urlUtil;
        this.linkRecordTagMapper = linkRecordTagMapper;
        this.tagMapper = tagMapper;
    }

    @GetMapping("/pages/linkRecord.html")
    public ResponseEntity<byte[]> connectionRequest(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        InputStream is = getClass().getClassLoader().getResourceAsStream("static/pages/linkRecord.html");
        if (is == null) {
            return ResponseEntity.notFound().build();
        }
        byte[] bytes = is.readAllBytes();
        return ResponseEntity.ok(bytes);
    }

    @GetMapping("/linkRecord")
    public List<LinkRecord> getLinkRecord(HttpServletRequest req, HttpServletResponse resp,
                                           @RequestParam Map<String, String> allParams) {
        List<LinkRecord> records = recordManagement.getLinkRecord(allParams);
        for (LinkRecord record : records) {
            List<Tag> tags = linkRecordTagMapper.selectTagsByLinkRecordId(record.getId());
            List<String> tagNames = tags.stream().map(Tag::getName).collect(Collectors.toList());
            record.setTags(tagNames);
        }
        return records;
    }

    @GetMapping("/tags")
    public List<Tag> getAllTags(HttpServletRequest req, HttpServletResponse resp) {
        return recordManagement.getAllTags();
    }

    @PostMapping("/url/metadata")
    public LinkRecord getURLMetadata(HttpServletRequest req, HttpServletResponse resp,
                                     @RequestBody Map<String, String> body) {
        String url = body.get("url");
        if (url == null || url.isEmpty()) {
            return null;
        }
        return urlUtil.getURLMetadata(url);
    }

    @PostMapping("/linkRecord")
    public ResponseEntity<List<LinkRecord>> postLinkRecord(HttpServletRequest req, HttpServletResponse resp,
                                                           @RequestBody LinkRecord record) {
        List<LinkRecord> result = recordManagement.postLinkRecord(record);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/linkRecord/{id}")
    public List<LinkRecord> putLinkRecord(HttpServletRequest req, HttpServletResponse resp,
                                          @PathVariable Integer id,
                                          @RequestBody LinkRecord record) {
        record.setId(id.longValue());
        return recordManagement.putLinkRecord(record);
    }

    @DeleteMapping("/linkRecord/{id}")
    public ResponseEntity<Void> deleteLinkRecord(HttpServletRequest req, HttpServletResponse resp,
                                                 @PathVariable Integer id) {
        recordManagement.deleteLinkRecord(id);
        return ResponseEntity.noContent().build();
    }
}
