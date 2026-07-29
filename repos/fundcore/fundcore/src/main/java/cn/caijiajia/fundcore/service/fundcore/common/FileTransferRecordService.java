package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.common.FileTransferRecordBo;
import cn.caijiajia.fundcore.domain.FileTransferRecord;
import cn.caijiajia.fundcore.domain.FileTransferRecordExample;
import cn.caijiajia.fundcore.mapper.FileTransferRecordMapper;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 文件传输service类
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FileTransferRecordService {

    @Autowired
    private FileTransferRecordMapper fileTransferRecordMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Transactional(rollbackFor = Exception.class)
    public void batchSaveFileTransferRecord(List<FileTransferRecordBo> fileTransferRecordBos) {
        fileTransferRecordBos.forEach(fileTransferRecordBo -> {
            try {
                FileTransferRecord fileTransferRecord = modelMapper.map(fileTransferRecordBo,FileTransferRecord.class);
                fileTransferRecordMapper.insertSelective(fileTransferRecord);
            } catch (Exception e) {
                log.warn("save file transfer record error", e);
            }
        });
    }

    public void updateFileTransferRecord(FileTransferRecordBo fileTransferRecordBo) {

        try {
            if (Strings.isNullOrEmpty(fileTransferRecordBo.getBizSerial()) && Strings.isNullOrEmpty(fileTransferRecordBo.getFileType())) {
                log.warn("update file transfer record error, parameter is null");
                return;
            }

            FileTransferRecord fileTransferRecord = new FileTransferRecord();
            if (!Strings.isNullOrEmpty(fileTransferRecordBo.getIdCardStart())) {
                fileTransferRecord.setIdCardStart(fileTransferRecordBo.getIdCardStart());
            }
            if (!Strings.isNullOrEmpty(fileTransferRecordBo.getIdCardEnd())) {
                fileTransferRecord.setIdCardEnd(fileTransferRecordBo.getIdCardEnd());
            }

            if (!Strings.isNullOrEmpty(fileTransferRecordBo.getFilePath())) {
                fileTransferRecord.setFilePath(fileTransferRecordBo.getFilePath());
            }
            if (fileTransferRecordBo.getTransferTime() != null) {
                fileTransferRecord.setTransferTime(fileTransferRecordBo.getTransferTime());
            }
            if (fileTransferRecordBo.getRetryTimes() != null && fileTransferRecordBo.getRetryTimes() > 0) {
                fileTransferRecord.setRetryTimes(fileTransferRecordBo.getRetryTimes());
            }
            if (!Strings.isNullOrEmpty(fileTransferRecordBo.getFailReason())) {
                fileTransferRecord.setFailReason(fileTransferRecordBo.getFailReason());
            }

            if (!Strings.isNullOrEmpty(fileTransferRecordBo.getStatus())) {
                fileTransferRecord.setStatus(fileTransferRecordBo.getStatus());
            }

            FileTransferRecordExample example = new FileTransferRecordExample();
            FileTransferRecordExample.Criteria criteria = example.createCriteria()
                    .andBizSerialEqualTo(fileTransferRecordBo.getBizSerial());
            if (!Strings.isNullOrEmpty(fileTransferRecordBo.getFileType())) {
                criteria.andFileTypeEqualTo(fileTransferRecordBo.getFileType());
            }
            if (CollectionUtils.isNotEmpty(fileTransferRecordBo.getFileTypes())) {
                criteria.andFileTypeIn(fileTransferRecordBo.getFileTypes());
            }
            if (!Strings.isNullOrEmpty(fileTransferRecordBo.getContractName())) {
                criteria.andContractNameEqualTo(fileTransferRecordBo.getContractName());
            }

            fileTransferRecordMapper.updateByExampleSelective(fileTransferRecord, example);
        } catch (Exception e) {
            log.warn("update file transfer record error", e);
        }
    }

}
