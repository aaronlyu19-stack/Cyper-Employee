package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.constants.CreditIdcardOcrEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.credit.OcrSceneType;
import cn.caijiajia.channelcoreapi.repository.mapper.IDCardOcrRecordMapper;
import cn.caijiajia.channelcoreapi.repository.po.IDCardOcrRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

/**
 * <pre>
 * 进件ocr识别记录表
 * </pre>
 *
 * @author lianting
 * @date 2025/06/10
 */
@Repository
public class IDCardOcrRecordRepository extends BaseRepository {

    @Autowired
    private IDCardOcrRecordMapper iDCardOcrRecordMapper;
    private static final String CREATEANDUPDATEBY = "SYSTEM";

    /**
     * 保存进件ocr识别记录
     *
     * @param iDCardOcrRecord 进件ocr识别记录
     */
    public void save(IDCardOcrRecord iDCardOcrRecord) {
        super.apply(() -> {
            iDCardOcrRecord.setCreatedAt(LocalDateTime.now());
            iDCardOcrRecord.setCreatedBy(CREATEANDUPDATEBY);
            iDCardOcrRecord.setUpdatedAt(LocalDateTime.now());
            iDCardOcrRecord.setUpdatedBy(CREATEANDUPDATEBY);
            final int i = iDCardOcrRecordMapper.save(iDCardOcrRecord);
            ValidateUtil.checkArgument(i == 1, "保存进件ocr识别记录失败");
        });
    }


    /**
     * 更改ocr识别记录结果
     * @param bizSerial 业务流水号
     * @param sceneType ocr场景
     * @param checkOcrInfoResult ocr结果
     */
    public void updateCheckResult(String bizSerial, OcrSceneType sceneType, Indicator checkOcrInfoResult) {
        super.apply(() -> {
            IDCardOcrRecord iDCardOcrRecord = new IDCardOcrRecord();
            CreditIdcardOcrEnum creditIdcardOcrEnum = checkOcrInfoResult.isTrue() ? CreditIdcardOcrEnum.CREDIT_OCR_VERIFY_SUCCESS : CreditIdcardOcrEnum.CREDIT_OCR_VERIFY_FAIL;
            iDCardOcrRecord.setResCode(creditIdcardOcrEnum.getCode());
            Condition<IDCardOcrRecord> condition = new Condition<>(IDCardOcrRecord.class);
            condition.and().andEqual(IDCardOcrRecord::getBizSerial, bizSerial)
                    .andEqual(IDCardOcrRecord::getScene_type, sceneType);
            int update = iDCardOcrRecordMapper.update(iDCardOcrRecord, condition);
            ValidateUtil.checkArgument(update != 0, "更细ocr识别记录失败");
        });
    }



}
