package cn.caijiajia.lendengine.service.extend;

import cn.caijiajia.lendengine.domain.TExtension;

import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/6/22 18:18
 * @Description:
 */
public interface IExtendService {

    /**
     * 保存扩展信息
     * @param extNo 扩展编号
     * @param content 扩展内容
     */
    void save(String extNo, String content);

    /**
     * 更新扩展信息
     * @param extNo 扩展编号
     * @param content 扩展内容
     */
    void update(String extNo, String content);

    /**
     * 单条获取扩展信息
     * @param extNo 扩展编号
     * @return 扩展信息
     */
    String getContent(String extNo);

    /**
     * 批量获取扩展信息
     * @param extNos 扩展编号列表
     * @return 扩展信息列表
     */
    List<TExtension> getTextension(List<String> extNos);
}
