package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.bo.RefundConfigBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.domain.RefundAttachment;
import cn.caijiajia.accountingoperation.domain.RefundAttachmentExample;
import cn.caijiajia.accountingoperation.mapper.RefundAttachmentMapper;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * @author yuyizhao
 */
@Service
public class RefundAttachmentService {
    @Autowired
    private RefundAttachmentMapper attachmentMapper;
    @Autowired
    private FileUploadService fileUploadService;
    @Autowired
    private Configs configs;

    @Autowired
    private RefundAttachmentMapper refundAttachmentMapper;


    public RefundAttachment upload(MultipartFile file) {
        String attachmentNo = UUID.randomUUID().toString();
        String fileName = file.getOriginalFilename();
        String url = uploadFile(file, attachmentNo);
        return saveAttachment(attachmentNo, fileName, url,file.getContentType());
    }

    public Pair<RefundAttachment, InputStream> download(String attachmentNo) {
        RefundAttachmentExample example = new RefundAttachmentExample();
        example.createCriteria().andAttachmentNoEqualTo(attachmentNo);
        List<RefundAttachment> attachments = attachmentMapper.selectByExample(example);
        RefundAttachment attachment = CollectionUtils.isEmpty(attachments) ? null : attachments.get(0);
        if (attachment != null) {
            InputStream inputStream = fileUploadService.download(attachmentNo, folderPath());
            return Pair.of(attachment, inputStream);
        }
        throw new CjjClientException(12001, "文件不存在");
    }

    private String uploadFile(MultipartFile file, String attachmentNo) {
        return fileUploadService.upload(attachmentNo, folderPath(), file);
    }

    public String folderPath() {
        RefundConfigBo refundConfig = configs.getRefundConfig();
        String folderPath = refundConfig.getAttachmentFolderPath();
        Checker.checkArgument(StringUtils.isNotBlank(folderPath), "附件路径未配置，请核对");
        return folderPath;
    }

    private RefundAttachment saveAttachment(String attachmentNo, String fileName, String fileUrl,String contentType) {
        RefundAttachment attachment = new RefundAttachment();
        attachment.setAttachmentNo(attachmentNo);
        attachment.setAttachmentName(fileName);
        attachment.setAttachmentUrl(fileUrl);
        attachment.setUploadTime(new Date());
        attachment.setCreatedAt(new Date());
        attachment.setRefundNo("");
        attachment.setContentType(contentType);
        attachmentMapper.insertSelective(attachment);
        return attachment;
    }

    public List<RefundAttachment> selectWithAttachmentNo(String attachmentNo) {
        RefundAttachmentExample example = new RefundAttachmentExample();
        example.createCriteria().andAttachmentNoEqualTo(attachmentNo);
        return refundAttachmentMapper.selectByExample(example);

    }
}
