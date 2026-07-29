package cn.caijiajia.lendengine.service.lend.v4.service.servicefuse.dto;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class HttpFuseResp<T> {

    private T data;

    /**
     * 是否已熔断
     */
    private boolean fused;

    /**
     * 熔断原因
     */
    private String fuseDesc;

    public static <T> HttpFuseResp<T> success(T data) {
        HttpFuseResp<T> resp = new HttpFuseResp<>();
        resp.setData(data);
        resp.setFused(false);
        return resp;
    }

    public static <T> HttpFuseResp<T> fuse(T data, String fuseDesc) {
        HttpFuseResp<T> resp = new HttpFuseResp<>();
        resp.setData(data);
        resp.setFused(true);
        resp.setFuseDesc(fuseDesc);
        return resp;
    }
}
