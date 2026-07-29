package cn.caijiajia.hbloandeal.service.lend;

import cn.caijiajia.hbloandeal.mapper.LendConfirmRecordMapper;
import cn.caijiajia.hbloandeal.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author shehong
 * @date 2019/12/17
 */
@Slf4j
@Service
public class CleanDataService {

    @Autowired
    private LendConfirmRecordMapper lendConfirmRecordMapper;

    public void deleteLendConfirmRecords(Integer intervalDays,Integer batchDeleteSize) {
        try {
            log.info("start clean lend_confirm_record");
            Date targetDate = DateUtil.plusDays(new Date(), intervalDays);
            int minId = lendConfirmRecordMapper.getMinIdWithDate(targetDate);
            int maxId = lendConfirmRecordMapper.getMaxIdWithDate(targetDate);
            while (minId + batchDeleteSize <= maxId) {
                lendConfirmRecordMapper.batchDeleteRecords(minId, minId + batchDeleteSize);
                minId += batchDeleteSize;
                log.info("clean device lend_confirm_record start id is {}", minId);
            }
            lendConfirmRecordMapper.batchDeleteRecords(minId, maxId);
            log.info("finish clean lend_confirm_record");
        } catch (Exception e) {
            log.error("clean lend_confirm_record fail", e);
            throw e;
        }
    }
}
