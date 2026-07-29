package cn.caijiajia.channelcore.service.common.access;

public interface WarpIAccessService extends IAccessService{

	/** 弃用 **/
	default boolean access(String md5, String productId, String userId) {
		return false;
	}
	
	boolean access(Object... objects);
}
