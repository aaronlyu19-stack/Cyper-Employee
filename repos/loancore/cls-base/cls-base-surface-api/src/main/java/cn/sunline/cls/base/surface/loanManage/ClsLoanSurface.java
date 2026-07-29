package cn.sunline.cls.base.surface.loanManage;

import java.util.Map;

import cn.sunline.cls.base.surface.loanManage.item.BlockCodeItem;
import cn.sunline.cls.base.surface.loanManage.item.TxnAdjRegParam;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.param.def.BlockCode;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/** 
 * <p>
 * CLS_LOAN : 借据信息表 Surface 接口
 * </p>
 * @version 1.0 2019-07-13 修改内容:初版
 */ 
public interface ClsLoanSurface {

	/** 
	 * <p>
	 * 查询CLS_LOAN : 借据信息表列表
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询CLS_LOAN : 锁定码
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsLoanCodeList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询CLS_LOAN : 调账申请
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsTxnAdjLoanList(FetchRequest request) throws Exception;
	/** 
	 * <p>
	 * 查询CLS_LOAN : 核销
	 * </p>
	 * @param request
	 * @return
	 * @throws Exception
	 */
	FetchResponse<?> queryClsCancelLoanList(FetchRequest request) throws Exception;
	
	/**
	 * 锁定码维护弹出框数据初始化加载
	 * @param billNo
	 * @return
	 */
	Map<String,String> modifyForm(String billNo) throws Exception;
	/**
	 * 锁定码维护保存
	 * @param item
	 */
	void saveCode(BlockCodeItem item) throws Exception;
	
	/**
	 * 检查借据是否存在在途订单
	 * @param billNo
	 * @return Boolean
	 * @throws Exception
	 */
	Boolean checkHasJourneyOrder(String billNo) throws Exception;
	/**
	 * 加载调账申请弹出框数据
	 * @param billNo
	 * @return
	 */
	Map<String, String> initTxnApllyPage(String billNo);
	/**
	 * 调账申请提交保存
	 * @param item
	 */
	void saveTxnAdjReg(TxnAdjRegParam item) throws Exception;
	/**
	 * 五级分类调整弹出框数据初始化加载
	 * @param billNo
	 * @return
	 */
	Map<String, String> fiveTierData(String billNo);
	/**
	 * 
	 * 根据借据号查询借据信息
	 * @param billNo
	 * @return
	 */
	ClsLoan getClsLoan(String billNo);
	/**
	 * 保存修改数据
	 * @param odlclsLoan
	 */
	void save(ClsLoan clsLoan);
	
	/**
	 * 查询锁定码参数，除C，0-9不显示，其他的锁定码参数均显示；
	 * @return
	 * @throws Exception
	 */
	Map<String, BlockCode> queryCodeExcludeC() throws Exception;

}
