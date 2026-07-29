package cn.sunline.cls.base.service.api.frontInterfase;

import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;

import cn.sunline.feignReq.LockCodeReq;
import cn.sunline.feignReq.LockCodeResultResp;



/**
 * 页面锁定码操作接口
 * @author gaomeiling
 *
 */
public interface LockCodeInterfase {
	/**
	 * 锁定码操作加载期供
	 * @param req
	 * @return
	 */
	public LockCodeResultResp termQueryGroup(@RequestBody LockCodeReq req);
	/**
	 * 列表展示
	 * @param req
	 * @return
	 */
	public List<LockCodeResultResp> listQueryGroup(@RequestBody LockCodeReq req);
	/**
	 * 修改停息停费状态
	 * @param req
	 * @return
	 */
	public LockCodeResultResp editTermGroup(@RequestBody LockCodeReq req);
	/**
	 * 更新合同锁定码和借据锁定码
	 * @param req
	 * @return
	 */
	public LockCodeResultResp editLockCodeGroup(@RequestBody LockCodeReq req);
}
