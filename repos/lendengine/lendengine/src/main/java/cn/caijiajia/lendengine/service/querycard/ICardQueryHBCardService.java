package cn.caijiajia.lendengine.service.querycard;

/**
 * @author jiangweifeng
 * @date
 * @description 从还呗卡系统查询卡信息接口类
 */
public interface ICardQueryHBCardService {

    /**
     * 从还呗卡系统查询卡信息
     *
     * @param uid
     * @return
     */
    CardQueryOutput getHBCards(String uid);

}
