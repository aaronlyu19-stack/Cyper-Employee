package cn.sunline.cls.base.facility.constants;

/**
 * 开发规范
 */
public class ReadMe {
	
	/**
	 * 常量定义		cn.sunline.cls.base.facility.constants.Constants
	 * 公用查询方法	cn.sunline.cls.base.facility.query.*
	 * 公用实体操作	cn.sunline.cls.base.facility.XXX.*
	 */
	
	/**
	 * 方法名命名
	 * 
	 *  newEntity		不持久化
	 *  saveEntity		持久化
	 *  mergeEntity		合并后持久化
	 *  updateEntity	更新
	 *  findEntityBy..	查询类
	 */
	
	
	/** ------------- 联机交易接口命名规范 ------------------**/
	/**
	 * 后台金融服务交易
	 * 
	 * part1-级别	对外-Txn		对内-Service
	 * part2-类型	金融-F		非金融-N
	 * part3-方向	借记-Debit	贷记-Credit	记账-Memo
	 * part4-交易	...
	 * 
	 * 例如: 还款入账TFCRepay = 对外T + 金融F + 贷记C + 还款入账Repay
	 * 
	 * 
	 * 后台服务管理类交易
	 * 
	 * part1-级别	对外-Txn		对内-Service
	 * part2-类型	金融-F		非金融-N
	 * part3-操作	维护-Maintenance		查询-Query	注册-Register	试算-Trial	验证-Verify
	 * part4-实体	…				
	 * 
	 * 例如: 建立借据TNRLoanSetup = 对外交易T + 非金融N + 注册R + 借据建立LoanSetup
	 * 
	 */
	
	/**
	 * 请求、响应类
	 * 
	 * 命名规范：交易前缀 + 交易主体 + Req/Resp
	 * 
	 * 例如:  还款请求体 = TFCRepayReq
	 *        还款响应体 = TFCRepayResp
	 */

	/**
	 * 接口链路处理类
	 * 
	 * 命名规范：交易前缀 + 交易主体 + 交易链路 + Filter
	 * 
	 * 交易链路命名规范：
	 * 1.报文请求检查 = CheckReq
	 * 2.加载业务数据并校验 = LoadCheck
	 * 3.业务处理主体 = ProcBiz
	 * 4.支付平台交互 = ProcPay
	 * 
	 * 例如:  还款交易报文请求：TFCRepayCheckReqFilter
	 */
	
}
