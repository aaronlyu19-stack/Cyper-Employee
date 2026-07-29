package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.ContractDetailFileMapper;
import cn.caijiajia.channelcoreapi.repository.po.ContractDetailFile;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 协议对账文件明细
 *
 * @author liuchenglong
 * @date 2025-09-09 11:45
 */
@Repository
@RequiredArgsConstructor
public class ContractDetailFileRepository extends BaseRepository {

    private final ContractDetailFileMapper contractDetailFileMapper;

    /**
     * 基于uk主键进行更新操作
     * <p>
     * 注意: 数据长度小于两千
     *
     * @param detail 数据长度小于两千
     * @return 更新数量
     */
    public int batchSaveOrUpdate(List<ContractDetailFile> detail) {
        return super.apply(() -> contractDetailFileMapper.batchInsertonDupkeyUpd(detail));
    }

    /**
     * 查询协议明细
     *
     * @param batchNo   批次号
     * @param channel   渠道
     * @param sceneType 场景
     * @param bizSerial 业务流水
     * @return 列表
     */
    public List<ContractDetailFile> findContractDetailFile(String batchNo,
                                                           String channel,
                                                           String sceneType,
                                                           String bizSerial) {
        return super.apply(() -> {
            Condition<ContractDetailFile> queryCondition = new Condition<>(ContractDetailFile.class);
            queryCondition.and()
                    .andEqual(ContractDetailFile::getChannel, channel)
                    .andEqual(ContractDetailFile::getBatchNo, batchNo)
                    .andEqual(ContractDetailFile::getSceneType, sceneType)
                    .andEqual(ContractDetailFile::getBizSerial, bizSerial);
            return contractDetailFileMapper.findAllByCondition(queryCondition);
        });
    }

    /**
     * 查询虚拟协议模版占位的分片数据
     *
     * @param batchNoList   批次号
     * @param channel       渠道
     * @param sceneType     协议场景
     * @param codeList      code码状态
     * @param shardingTotal 分片总数
     * @param shardingItem  分片序号
     * @param limit         查询条数
     * @return 协议明细
     */
    public List<ContractDetailFile> queryVirtualTemplateWithSharding(List<String> batchNoList,
                                                                     String channel,
                                                                     String sceneType,
                                                                     List<String> codeList,
                                                                     Integer shardingTotal,
                                                                     Integer shardingItem,
                                                                     Integer limit) {
        return super.apply(() -> contractDetailFileMapper.queryVirtualTemplateWithSharding(
                batchNoList
                , channel
                , sceneType
                , codeList
                , shardingTotal
                , shardingItem
                , limit
        ));
    }

    /**
     * 查询协议文件数量
     *
     * @param channel       渠道
     * @param batchNo       批次号
     * @param templateCodes 模板编号
     * @param codeList      状态码
     * @return 协议文件数量
     */
    public long countContractDetailFile(String channel, String batchNo, List<String> templateCodes, List<String> codeList) {
        return apply(() -> {
            Condition<ContractDetailFile> queryCondition = new Condition<>(ContractDetailFile.class);
            queryCondition.and()
                    .andEqual(ContractDetailFile::getChannel, channel)
                    .andEqual(ContractDetailFile::getBatchNo, batchNo)
                    .andIn(ContractDetailFile::getTemplateCode, templateCodes)
                    .andIn(ContractDetailFile::getCode, codeList);
            return contractDetailFileMapper.countByCondition(queryCondition);
        });
    }

    /**
     * 根据ID更新
     *
     * @param contractDetailFile contractDetailFile
     */
    public void updateById(ContractDetailFile contractDetailFile) {
        super.apply(() -> {
            if (contractDetailFile.getUpdatedAt() == null) {
                contractDetailFile.setUpdatedAt(LocalDateTime.now());
            }
            contractDetailFileMapper.updateByPrimaryKey(contractDetailFile);
        });
    }

}
