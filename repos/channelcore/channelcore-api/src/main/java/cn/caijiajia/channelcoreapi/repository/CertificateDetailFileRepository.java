package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.CertificateDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.CertificateDetailFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 凭证记录表
 *
 * @author wangtaotao
 * @date 2025-11-20
 */
@Repository
@RequiredArgsConstructor
public class CertificateDetailFileRepository extends BaseRepository {

    private final CertificateDetailFileMapper certificateDetailFileMapper;

    /**
     * 基于uk主键进行批量插入或更新操作
     * <p>
     * 注意: 数据长度小于两千
     *
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    public int batchSaveOrUpdate(List<CertificateDetailFile> detail) {
        return super.apply(() -> certificateDetailFileMapper.batchInsertonDupkeyUpd(detail));
    }

    /**
     * 查询凭证记录
     *
     * @param batchNo         批次号
     * @param channel         渠道
     * @param certificateType 凭证类型
     * @param bizSerial       业务流水号
     * @return 列表
     */
    public List<CertificateDetailFile> findCertificateDetailFile(String batchNo,
                                                                 String channel,
                                                                 String certificateType,
                                                                 String bizSerial) {
        return super.apply(() -> certificateDetailFileMapper.queryCertificateDetailFile(
                batchNo, channel, certificateType, bizSerial));
    }

    /**
     * 根据UID查询凭证记录
     *
     * @param uid             用户UID
     * @param certificateType 凭证类型
     * @return 列表
     */
    public List<CertificateDetailFile> findByUid(String uid, String certificateType) {
        return apply(() -> {
            Condition<CertificateDetailFile> queryCondition = new Condition<>(CertificateDetailFile.class);
            queryCondition.and()
                    .andEqual(CertificateDetailFile::getUid, uid)
                    .andEqual(CertificateDetailFile::getCertificateType, certificateType);
            return certificateDetailFileMapper.findAllByCondition(queryCondition);
        });
    }

    /**
     * 根据订单号查询凭证记录
     *
     * @param billNo          订单号
     * @param certificateType 凭证类型
     * @return 列表
     */
    public List<CertificateDetailFile> findByBillNo(String billNo, String certificateType) {
        return apply(() -> {
            Condition<CertificateDetailFile> queryCondition = new Condition<>(CertificateDetailFile.class);
            queryCondition.and()
                    .andEqual(CertificateDetailFile::getBillNo, billNo)
                    .andEqual(CertificateDetailFile::getCertificateType, certificateType);
            return certificateDetailFileMapper.findAllByCondition(queryCondition);
        });
    }

    /**
     * 统计凭证数量
     *
     * @param channel         渠道
     * @param batchNo         批次号
     * @param certificateType 凭证类型
     * @param codeList        状态码
     * @return 凭证数量
     */
    public long countCertificateDetailFile(String channel, String batchNo, String certificateType, List<String> codeList) {
        return apply(() -> {
            Condition<CertificateDetailFile> queryCondition = new Condition<>(CertificateDetailFile.class);
            queryCondition.and()
                    .andEqual(CertificateDetailFile::getChannel, channel)
                    .andEqual(CertificateDetailFile::getBatchNo, batchNo)
                    .andEqual(CertificateDetailFile::getCertificateType, certificateType)
                    .andIn(CertificateDetailFile::getCode, codeList);
            return certificateDetailFileMapper.countByCondition(queryCondition);
        });
    }

    /**
     * 根据ID更新
     *
     * @param certificateDetailFile certificateDetailFile
     */
    public void updateById(CertificateDetailFile certificateDetailFile) {
        super.apply(() -> {
            if (certificateDetailFile.getUpdatedAt() == null) {
                certificateDetailFile.setUpdatedAt(LocalDateTime.now());
            }
            certificateDetailFileMapper.updateByPrimaryKey(certificateDetailFile);
        });
    }

    /**
     * 分页查询凭证文件数据
     * <p>
     * 注意：此方法不会count查询，所以pageInfo页数失效的
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param page      页码
     * @param pageSize  页长
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public PageInfo<CertificateDetailFile> findRechargeCertificateFileByPage(String batchNo, String code, int page, int pageSize, Integer startLine, Integer endLine) {
        PageMethod.startPage(page, pageSize, false);
        List<CertificateDetailFile> list = this.findCertificateByCodeAndIntervalLine(batchNo, code, startLine, endLine);
        return new PageInfo<CertificateDetailFile>(list);
    }

    /**
     * 查询凭证明细数据
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public List<CertificateDetailFile> findCertificateByCodeAndIntervalLine(String batchNo, String code, Integer startLine, Integer endLine) {
        return super.apply(() -> {
            Condition<CertificateDetailFile> condition = new Condition<>(CertificateDetailFile.class);
            if (startLine != null && endLine != null) {
                condition.and()
                        .andEqual(CertificateDetailFile::getBatchNo, batchNo)
                        .andEqual(CertificateDetailFile::getCode, code)
                        .andBetween(CertificateDetailFile::getLineNo, startLine, endLine);
            } else {
                condition.and()
                        .andEqual(CertificateDetailFile::getBatchNo, batchNo)
                        .andEqual(CertificateDetailFile::getCode, code);
            }
            return certificateDetailFileMapper.findAllByConditionHints(condition, new Hints<CertificateDetailFile>().addSort(CertificateDetailFile::getLineNo, Direction.ASC));
        });
    }

}