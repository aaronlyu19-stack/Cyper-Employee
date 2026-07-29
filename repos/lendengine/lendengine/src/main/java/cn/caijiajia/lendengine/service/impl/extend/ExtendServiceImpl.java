package cn.caijiajia.lendengine.service.impl.extend;

import cn.caijiajia.lendengine.domain.TExtension;
import cn.caijiajia.lendengine.domain.TExtensionExample;
import cn.caijiajia.lendengine.mapper.TExtensionMapper;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.util.Args;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

@Slf4j
@Service
public class ExtendServiceImpl implements IExtendService {

    @Autowired
    TExtensionMapper tExtensionMapper;

    @Override
    public void save(String extNo, String content) {
        //保存大数据字段，判断编号和内容是否为空，之后进行保存
        Args.notNull(extNo, "extNo");
        Args.notNull(content, "content");
        TExtension tExtension = new TExtension();
        tExtension.setExtNo(extNo);
        tExtension.setContent(content);
        tExtensionMapper.insertSelective(tExtension);
    }

    @Override
    public void update(String extNo, String content) {
        //根据编号和内容，进行数据更新
        Args.notNull(extNo, "extNo");
        Args.notNull(content, "content");
        TExtensionExample tExtensionExample = new TExtensionExample();
        tExtensionExample.createCriteria().andExtNoEqualTo(extNo);
        TExtension targetTExtension = new TExtension();
        targetTExtension.setExtNo(extNo);
        targetTExtension.setContent(content);
        tExtensionMapper.updateByExampleSelective(targetTExtension, tExtensionExample);
    }

    @Override
    public String getContent(String extNo) {
        //根据编号获得大字段内容
        if (extNo != null) {
            TExtensionExample tExtensionExample = new TExtensionExample();
            tExtensionExample.createCriteria().andExtNoEqualTo(extNo);
            List<TExtension> tExtensionList = tExtensionMapper.selectByExampleWithBLOBs(tExtensionExample);
            if (!CollectionUtils.isEmpty(tExtensionList)) {
                TExtension tExtension = tExtensionList.get(0);
                return tExtension.getContent();
            }
            return null;
        }
        return null;

    }

    /**
     * 通过编号查询所有扩展信息
     *
     * @param extNos 扩展表唯一编号
     * @return 返回
     */
    @Override
    public List<TExtension> getTextension(List<String> extNos) {
        TExtensionExample tExtensionExample = new TExtensionExample();
        tExtensionExample.createCriteria().andExtNoIn(extNos);
        List<TExtension> tExtensionList = tExtensionMapper.selectByExampleWithBLOBs(tExtensionExample);
        if (!CollectionUtils.isEmpty(tExtensionList)) {
            return tExtensionList;
        }
        return Collections.emptyList();
    }
}
