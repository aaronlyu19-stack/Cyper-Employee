package cn.caijiajia.payment.service.cbs;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.CbsModifyTypeEnum;
import cn.caijiajia.payment.repository.dto.CbsCnapsInfo;
import cn.caijiajia.payment.repository.master.CbsCnapsInfoMapper;
import cn.caijiajia.payment.repository.manager.master.impl.CbsCnapsInfoRepo;
import cn.caijiajia.payment.vo.cbs.CbsSyncResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * CBS数据服务
 * 处理数据的保存、更新和逻辑删除
 *
 * @author CBS System
 * @date 2026-02-03
 */
@Slf4j
@Service
public class CbsDataService {

    @Autowired
    private CbsCnapsInfoMapper cbsCnapsInfoMapper;

    @Autowired
    private CbsCnapsInfoRepo cbsCnapsInfoRepo;

    /**
     * 批量保存或更新数据
     *
     * @param dataList 数据列表
     * @param channelType 渠道类型
     * @return 保存成功的记录数
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    public int batchSaveOrUpdate(List<CbsSyncResponse.CbsSyncDataItem> dataList, String channelType) {
        if (CollectionUtils.isEmpty(dataList)) {
            log.warn("CBS批量保存数据为空");
            return 0;
        }

        log.info("CBS批量保存开始，数据条数={}, 渠道={}", dataList.size(), channelType);

        int successCount = 0;
        List<CbsCnapsInfo> insertList = new ArrayList<>();

        for (CbsSyncResponse.CbsSyncDataItem item : dataList) {
            try {
                // 数据转换和校验
                CbsCnapsInfo entity = convertToEntity(item, channelType);
                if (entity == null) {
                    log.warn("CBS数据转换失败，跳过该条数据: {}", item.getCnapsCode());
                    continue;
                }

                // 根据cnaps_code查询是否存在
                CbsCnapsInfo existing = cbsCnapsInfoRepo.selectByCnapsCode(entity.getCnapsCode());

                if (existing != null) {
                    // 记录存在，更新
                    entity.setId(existing.getId());

                    // 如果是作废类型，设置逻辑删除标记
                    if (CbsModifyTypeEnum.D.equals(item.getModifyType())) {
                        entity.setIsDeleted(1);
                    }

                    cbsCnapsInfoMapper.updateByPrimaryKey(entity);
                    successCount++;
                } else {
                    // 记录不存在，加入批量插入列表
                    // 如果是作废类型，设置逻辑删除标记
                    if (CbsModifyTypeEnum.D.equals(item.getModifyType())) {
                        entity.setIsDeleted(1);
                    }

                    insertList.add(entity);
                }

            } catch (Exception e) {
                log.error("CBS处理单条数据异常，cnapsCode={}", item.getCnapsCode(), e);
                // 继续处理下一条，避免单条数据异常影响整体同步
            }
        }

        // 批量插入新记录
        if (CollectionUtils.isNotEmpty(insertList)) {
            try {
                int insertCount = 0;
                for (CbsCnapsInfo info : insertList) {
                    insertCount += cbsCnapsInfoMapper.save(info);
                }
                successCount += insertCount;
                log.info("CBS批量插入成功，插入条数={}", insertCount);
            } catch (Exception e) {
                log.error("CBS批量插入失败", e);
                throw e;
            }
        }

        log.info("CBS批量保存完成，成功条数={}", successCount);
        return successCount;
    }

    /**
     * 数据转换：CbsSyncDataItem -> CbsCnapsInfo
     *
     * @param item 同步数据项
     * @param channelType 渠道类型
     * @return 转换后的实体对象，如果item为null或cnapsCode为null则返回null
     */
    private CbsCnapsInfo convertToEntity(CbsSyncResponse.CbsSyncDataItem item, String channelType) {
        if (item == null || item.getCnapsCode() == null) {
            return null;
        }

        CbsCnapsInfo entity = new CbsCnapsInfo();
        entity.setBankCode(item.getBankCode());
        entity.setCityCode(item.getCityCode());
        entity.setCnapsCode(item.getCnapsCode());
        entity.setType(item.getType());
        entity.setExpiredDate(item.getExpiredDate());
        entity.setFullName(item.getFullName());
        entity.setModifyDate(item.getModifyDate());
        entity.setModifyType(item.getModifyType());
        entity.setRelateCode(item.getRelateCode() == null ? StringUtils.EMPTY : item.getRelateCode());
        entity.setStatus(item.getStatus());
        entity.setValidDate(item.getValidDate());
        entity.setBankTypeName(item.getBankTypeName());
        entity.setProvinceCode(item.getProvinceCode());
        entity.setCityName(item.getCityName());
        entity.setProvinceName(item.getProvinceName());
        entity.setIsDeleted(0); // 默认未删除
        entity.setChannelType(channelType);

        return entity;
    }
}
