package cn.caijiajia.lendengine.service.availablelimit;

/**
 * 可用额度计算V2
 */
public interface IAvailableLimitServiceV2 {

    AvailableLimitOutputV2 calcAvailableLimit(AvailableLimitInputV2 input);
}
