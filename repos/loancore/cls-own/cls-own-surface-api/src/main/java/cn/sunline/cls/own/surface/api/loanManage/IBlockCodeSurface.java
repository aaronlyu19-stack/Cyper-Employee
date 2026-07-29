package cn.sunline.cls.own.surface.api.loanManage;

import java.util.Map;

import org.springframework.ui.Model;

import cn.sunline.cls.own.surface.api.loanManage.protocol.BlockCodeReq;
import cn.sunline.cls.own.surface.api.loanManage.protocol.BlockCodeResp;
import cn.sunline.cls.own.surface.api.loanManage.protocol.item.BlockCodeItem;
import cn.sunline.dbs.PageInfo;

/**
 * 锁定码管理
 * @author chenpengyu 13526652680
 * 2017年7月11日 上午11:39:42
 */
public interface IBlockCodeSurface {
	
	/**
	 * 翻译锁定码
	 * @author chenpengyu
	 * 2017年7月27日 下午4:39:01
	 * @return
	 */
	Map<String, String> getBlockCodeTrans();
	
	/**
	 * 主页面数据
	 * @author chenpengyu 13526652680
	 * 2017年7月11日 上午11:41:08
	 */
	PageInfo<BlockCodeResp> queryList(BlockCodeReq req, PageInfo<BlockCodeResp> pageInfo);
	
	/**
	 * 维护页面跳转
	 * @author chenpengyu 13526652680
	 * 2017年7月18日 上午10:25:26
	 */
	Model modifyForm(Model model, String billNo);
	
	/**
	 * 保存锁定码维护结果
	 * @author chenpengyu 13526652680
	 * 2017年7月19日 下午2:27:25
	 */
	void saveCode(BlockCodeItem item);
	
}
