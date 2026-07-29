package cn.caijiajia.channelcoreapi.repository;

import cn.caijiajia.channelcoreapi.repository.mapper.*;
import cn.caijiajia.channelcoreapi.repository.po.*;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import com.github.pagehelper.PageInfo;
import com.github.pagehelper.page.PageMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 回灌对账数据库操作
 *
 * @author shaowei.duan
 * @date 2025-06-12
 */
@Repository
public class RechargeRecordRepository extends BaseRepository {
    @Autowired
    private LoanLendFileMapper loanLendFileMapper;
    @Autowired
    private LoanRepayDetailFileMapper loanRepayDetailFileMapper;
    @Autowired
    private LoanTermFileMapper loanTermFileMapper;
    @Autowired
    private ContractDetailFileMapper contractDetailFileMapper;
    @Autowired
    private LoanCompensateDetailFileMapper loanCompensateDetailFileMapper;

    /**
     * 分页查询借款文件数据
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param page      页码
     * @param pageSize  页长
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public PageInfo<LoanLendFile> findRechargeLoanLendFileByPage(String batchNo, String code, int page, int pageSize, Integer startLine, Integer endLine) {
        PageMethod.startPage(page, pageSize, false);
        List<LoanLendFile> list = this.findLendByCodeAndIntervalLine(batchNo, code, startLine, endLine);
        return new PageInfo<LoanLendFile>(list);
    }

    /**
     * 分页查询还款明细文件数据
     * <p>
     * 注意：次方法不会count查询，所pageInfo页数失效的
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param page      页码
     * @param pageSize  页长
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public PageInfo<LoanRepayDetailFile> findRechargeLoanRepayFileByPage(String batchNo, String code, int page, int pageSize, Integer startLine, Integer endLine) {
        PageMethod.startPage(page, pageSize, false);
        List<LoanRepayDetailFile> list = this.findRepayByCodeAndIntervalLine(batchNo, code, startLine, endLine);
        return new PageInfo<LoanRepayDetailFile>(list);
    }

    /**
     * 分页查询分期计划文件数据
     * <p>
     * 注意：次方法不会count查询，所pageInfo页数失效的
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param page      页码
     * @param pageSize  页长
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public PageInfo<LoanTermFile> findRechargeLoanTermFileByPage(String batchNo, String code, int page, int pageSize, Integer startLine, Integer endLine) {
        PageMethod.startPage(page, pageSize, false);
        List<LoanTermFile> list = this.findTermByCodeAndIntervalLine(batchNo, code, startLine, endLine);
        return new PageInfo<LoanTermFile>(list);
    }

    /**
     * 分页查询协议文件数据
     * <p>
     * 注意：次方法不会count查询，所pageInfo页数失效的
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param page      页码
     * @param pageSize  页长
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public PageInfo<ContractDetailFile> findRechargeContractFileByPage(String batchNo, String code, int page, int pageSize, Integer startLine, Integer endLine) {
        PageMethod.startPage(page, pageSize, false);
        List<ContractDetailFile> list = this.findContractByCodeAndIntervalLine(batchNo, code, startLine, endLine);
        return new PageInfo<ContractDetailFile>(list);
    }

    /**
     * 分页查询协议文件数据
     * <p>
     * 注意：次方法不会count查询，所pageInfo页数失效的
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param page      页码
     * @param pageSize  页长
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public PageInfo<LoanCompensateDetailFile> findRechargeCompensateDetailFileByPage(String batchNo, String type, String code, int page, int pageSize, Integer startLine, Integer endLine) {
        PageMethod.startPage(page, pageSize, false);
        List<LoanCompensateDetailFile> list = this.findCompensateByTypeAndCodeAndIntervalLine(batchNo, type, code, startLine, endLine);
        return new PageInfo<LoanCompensateDetailFile>(list);
    }

    /**
     * 查询借款文件数据
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public List<LoanLendFile> findLendByCodeAndIntervalLine(String batchNo, String code, Integer startLine, Integer endLine) {
        return super.apply(() -> {
            Condition<LoanLendFile> condition = new Condition<>(LoanLendFile.class);
            if (startLine != null && endLine != null) {
                condition.and()
                        .andEqual(LoanLendFile::getBatchNo, batchNo)
                        .andEqual(LoanLendFile::getCode, code)
                        .andBetween(LoanLendFile::getLineNo, startLine, endLine)
                ;
            } else {
                condition.and()
                        .andEqual(LoanLendFile::getBatchNo, batchNo)
                        .andEqual(LoanLendFile::getCode, code);
            }

            return loanLendFileMapper.findAllByConditionHints(condition, new Hints<LoanLendFile>().addSort(LoanLendFile::getLineNo, Direction.ASC));
        });
    }

    /**
     * 查询还款明细文件数据
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public List<LoanRepayDetailFile> findRepayByCodeAndIntervalLine(String batchNo, String code, Integer startLine, Integer endLine) {
        return super.apply(() -> {
            Condition<LoanRepayDetailFile> condition = new Condition<>(LoanRepayDetailFile.class);
            if (startLine != null && endLine != null) {
                condition.and()
                        .andEqual(LoanRepayDetailFile::getBatchNo, batchNo)
                        .andEqual(LoanRepayDetailFile::getCode, code)
                        .andBetween(LoanRepayDetailFile::getLineNo, startLine, endLine);
            } else {
                condition.and()
                        .andEqual(LoanRepayDetailFile::getBatchNo, batchNo)
                        .andEqual(LoanRepayDetailFile::getCode, code);
            }
            return loanRepayDetailFileMapper.findAllByConditionHints(condition, new Hints<LoanRepayDetailFile>().addSort(LoanRepayDetailFile::getLineNo, Direction.ASC));
        });
    }

    /**
     * 查询分期计划文件数据
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public List<LoanTermFile> findTermByCodeAndIntervalLine(String batchNo, String code, Integer startLine, Integer endLine) {
        return super.apply(() -> {
            Condition<LoanTermFile> condition = new Condition<>(LoanTermFile.class);
            if (startLine != null && endLine != null) {
                condition.and()
                        .andEqual(LoanTermFile::getBatchNo, batchNo)
                        .andEqual(LoanTermFile::getCode, code)
                        .andBetween(LoanTermFile::getLineNo, startLine, endLine);
            } else {
                condition.and()
                        .andEqual(LoanTermFile::getBatchNo, batchNo)
                        .andEqual(LoanTermFile::getCode, code);
            }

            return loanTermFileMapper.findAllByConditionHints(condition, new Hints<LoanTermFile>().addSort(LoanTermFile::getLineNo, Direction.ASC));
        });
    }

    /**
     * 查询分期计划文件数据
     *
     * @param batchNo    批次号
     * @param outOrderNo 外部流水号
     * @return 对象
     */
    public List<LoanTermFile> findTermByBatchNoAndOutOrderNo(String batchNo, String outOrderNo) {
        return super.apply(() -> {
            Condition<LoanTermFile> condition = new Condition<>(LoanTermFile.class);
            condition.and()
                    .andEqual(LoanTermFile::getBatchNo, batchNo)
                    .andEqual(LoanTermFile::getOutOrderNo, outOrderNo);
            return loanTermFileMapper.findAllByConditionHints(condition, new Hints<LoanTermFile>().addSort(LoanTermFile::getTermNo, Direction.ASC));
        });
    }

    /**
     * 查询协议明细数据
     *
     * @param batchNo   批次号
     * @param code      业务码
     * @param startLine 开始
     * @param endLine   结束
     * @return 对象
     */
    public List<ContractDetailFile> findContractByCodeAndIntervalLine(String batchNo, String code, Integer startLine, Integer endLine) {
        return super.apply(() -> {
            Condition<ContractDetailFile> condition = new Condition<>(ContractDetailFile.class);
            if (startLine != null && endLine != null) {
                condition.and()
                        .andEqual(ContractDetailFile::getBatchNo, batchNo)
                        .andEqual(ContractDetailFile::getCode, code)
                        .andBetween(ContractDetailFile::getLineNo, startLine, endLine);
            } else {
                condition.and()
                        .andEqual(ContractDetailFile::getBatchNo, batchNo)
                        .andEqual(ContractDetailFile::getCode, code);
            }
            return contractDetailFileMapper.findAllByConditionHints(condition, new Hints<ContractDetailFile>().addSort(ContractDetailFile::getLineNo, Direction.ASC));
        });
    }

    /**
     * 批量查询代偿明细文件数据
     *
     * @param batchNo   批次号
     * @param type      代偿类型
     * @param code      业务码
     * @param startLine 开始
     * @param endLine   结束
     * @return 列表
     */
    public List<LoanCompensateDetailFile> findCompensateByTypeAndCodeAndIntervalLine(String batchNo, String type, String code, Integer startLine, Integer endLine) {
        return super.apply(() -> {
            Condition<LoanCompensateDetailFile> condition = new Condition<>(LoanCompensateDetailFile.class);
            if (startLine != null && endLine != null) {
                condition.and()
                        .andEqual(LoanCompensateDetailFile::getBatchNo, batchNo)
                        .andEqual(LoanCompensateDetailFile::getCompensateType, type)
                        .andEqual(LoanCompensateDetailFile::getCode, code)
                        .andBetween(LoanCompensateDetailFile::getLineNo, startLine, endLine);
            } else {
                condition.and()
                        .andEqual(LoanCompensateDetailFile::getBatchNo, batchNo)
                        .andEqual(LoanCompensateDetailFile::getCompensateType, type)
                        .andEqual(LoanCompensateDetailFile::getCode, code);
            }
            return loanCompensateDetailFileMapper.findAllByConditionHints(condition, new Hints<LoanCompensateDetailFile>()
                    .addSort(LoanCompensateDetailFile::getLineNo, Direction.ASC));
        });
    }

    /**
     * 批量查询代偿明细文件数据
     *
     * @param batchNo 批次号
     * @param type    代偿类型
     * @param billNos 订单号
     * @return 列表
     */
    public List<LoanCompensateDetailFile> findCompensateByTypeAndBillNos(String batchNo, String type, List<String> billNos) {
        return super.apply(() -> {
            Condition<LoanCompensateDetailFile> condition = new Condition<>(LoanCompensateDetailFile.class);
            condition.and()
                    .andEqual(LoanCompensateDetailFile::getBatchNo, batchNo)
                    .andEqual(LoanCompensateDetailFile::getCompensateType, type)
                    .andIn(LoanCompensateDetailFile::getBillNo, billNos);
            return loanCompensateDetailFileMapper.findAllByConditionHints(condition,new Hints<LoanCompensateDetailFile>());
        });
    }
}
