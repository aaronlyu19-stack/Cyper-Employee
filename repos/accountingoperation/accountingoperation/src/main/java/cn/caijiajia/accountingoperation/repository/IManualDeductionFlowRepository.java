package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.common.bo.kuaiyu.ManualFeeInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.ManualDeductionQueryInput;
import cn.caijiajia.accountingoperation.domain.ManualDeductionFlow;
import cn.caijiajia.accountingoperation.domain.TManualFeeInfo;
import cn.caijiajia.accountingoperation.mapper.ManualDeductionFlowMapper;
import com.github.pagehelper.PageInfo;

import java.util.List;

/**
 * The repository layer that packaged the operations of
 * database about {@link ManualDeductionFlow}.
 *
 * @author Gintoki-97
 * @version 2019-03-05
 */
public interface IManualDeductionFlowRepository {

    /**
     * <p>Get a manual deduction flow record by given
     * bizSerial, the bizSerial is unique for each record.</p>
     *
     * @param bizSerial The given bizSerial
     * @return A {@link ManualDeductionFlow} instance for the record of given
     *         bizSerial, null will be return if cannot get the record.
     */
    ManualDeductionFlow getByBizSerial(String bizSerial);

    /**
     * <p>Get the manual deduction flow records by given
     * orderNo and uid, the uid && order no is not unique.</p>
     *
     * @param uid The given uid
     * @param orderNo The given orderNo
     * @return List of {@link ManualDeductionFlow} for the records of given
     *         bizSerial, empty list will be return if cannot get the record.
     */
    List<ManualDeductionFlow> listByUidAndOrderNo(String uid, String orderNo);

    /**
     * <p>Get the manual deduction flow records by given
     * query items, the pagination will be used.</p>
     *
     * @param manualDeductionQueryInput Contains the query items
     * @return List of {@link ManualDeductionFlow} for the records of give
     *         bizSerial, empty list will be return if cannot get the record.
     */
    PageInfo<ManualDeductionFlow> listByQueryItems(ManualDeductionQueryInput manualDeductionQueryInput);

    /**
     * <p>Save the given manual deduction flow object,
     * this method will call the {@link ManualDeductionFlowMapper#insertSelective(ManualDeductionFlow)}.</p>
     *
     * @param manualDeductionFlow Manual deduction flow record that need to be saved
     * @return The affected rows counts
     */
    int save(ManualDeductionFlow manualDeductionFlow);

    /**
     * <p>Update the given manual deduction flow object,
     * this method will call the {@link ManualDeductionFlowMapper#updateByPrimaryKeySelective(ManualDeductionFlow)},
     * so the given parameter should contains the ID field.</p>
     *
     * @param manualDeductionFlow Manual deduction flow record that need to be updated
     * @return The affected rows counts
     */
    int updateByPrimaryKeySelective(ManualDeductionFlow manualDeductionFlow);

    List<TManualFeeInfo> getManualFeeInfoByBizSerial(String bizSerial);

    void updateManualFeeInfo(ManualFeeInfo manualFeeInfo);
}