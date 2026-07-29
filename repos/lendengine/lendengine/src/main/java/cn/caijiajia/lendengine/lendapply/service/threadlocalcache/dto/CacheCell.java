package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto;

import lombok.Getter;
import lombok.Setter;

/**
 * @author liMingLiang
 */
@Getter
@Setter
public class CacheCell<T, R> {

    /**
     * 该类定义时，必须重写 {@link Object#hashCode()} 和 {@link Object#equals(Object)} 方法
     */
    private T req;

    private R resp;

    private String bizSerial;

    public static <T, R> CacheCell<T, R> build(T req, R resp) {
        CacheCell<T, R> cell = new CacheCell<>();
        cell.setReq(req);
        cell.setResp(resp);
        return cell;
    }

    public static <T, R> CacheCell<T, R> build(T req, R resp, String bizSerial) {
        CacheCell<T, R> cell = new CacheCell<>();
        cell.setReq(req);
        cell.setResp(resp);
        cell.setBizSerial(bizSerial);
        return cell;
    }
}
