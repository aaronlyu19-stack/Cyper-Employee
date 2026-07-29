package cn.sunline.cls.param.surface.impl;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.sunline.cls.param.def.BlockCode;
import cn.sunline.cls.param.service.ParameterFacility;
import cn.sunline.cls.param.surface.BlockCodeSurface;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

/**
 * @author zzq
 */
@Service
public class BlockCodeSurfaceImpl implements BlockCodeSurface {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    @PersistenceContext(unitName = "default")
    private EntityManager em;

    @Autowired
    private ParameterFacility parameterFacility;


    /**
     *  查询出数据列表以及条件查询
     * @param request
     * @param clazz
     * @return
     * @throws Exception
     */
    @Override
    public FetchResponse<?> queryblockCodeList(FetchRequest request,BlockCode blockCode) throws Exception {
        //获取全部数据
        List<BlockCode> bBlockCodes = new ArrayList<>();
        System.out.println("锁定码："+blockCode.getBlockCode());
        System.out.println("锁定码描述："+blockCode.getDescription());
        if(StringUtils.isNotBlank(blockCode.getBlockCode())&&StringUtils.isBlank(blockCode.getDescription())){
            BlockCode bBlockCode = parameterFacility.retrieveParameterObject(blockCode.getBlockCode(), BlockCode.class);
            if(null!=bBlockCode){
                bBlockCodes.add(bBlockCode);
            }
        }else{
            bBlockCodes = parameterFacility.retrieveParameterObjectList(BlockCode.class);
        }
        FetchResponse<BlockCode> bBlockCodeFetchResponse = new FetchResponse<>();
        bBlockCodeFetchResponse.setRows(bBlockCodes);
        bBlockCodeFetchResponse.setTotal(bBlockCodes.size());
        return bBlockCodeFetchResponse;
    }


    @Override
    public void addBlockCode(BlockCode blockCode) {
        BlockCode code = parameterFacility.retrieveParameterObject(blockCode.getBlockCode(), BlockCode.class);
        if (code != null) {
            throw new ProcessException("锁定码重复！");
        }
        parameterFacility.addNewParameter(blockCode.blockCode, blockCode.getBlockCode(), blockCode);
    }
    
    @Override
    public void copyBlockCode(BlockCode blockCode) {
    	BlockCode code = parameterFacility.retrieveParameterObject(blockCode.getBlockCode(), BlockCode.class);
        if (code != null) {
            throw new ProcessException("锁定码重复！");
        }
        parameterFacility.addNewParameter(blockCode.blockCode, blockCode.getBlockCode(), blockCode);
    }
    
    @Override
    public void updBlockCode(BlockCode bBlockCode) throws Exception {
        try {
            parameterFacility.updateParameterObject(bBlockCode.blockCode, bBlockCode.getBlockCode(), bBlockCode);
        } catch (ProcessException e) {
            throw new ProcessException("修改锁定码异常" + e.getMessage());
        }
    }

    /**
     *  删除参数
     * @param blockCode
     * @throws Exception
     */
    @Override
    public void delBlockCode(String [] blockCode) throws Exception {
        try {
            for (String id : blockCode) {
                parameterFacility.deleteParameterObject(id, BlockCode.class);
            }
        } catch (ProcessException e) {
            throw new ProcessException("删除锁定码异常" + e.getMessage());
        }
    }

    @Override
    public BlockCode findBlockCode(String blockcode) {
        return parameterFacility.retrieveParameterObject(blockcode, BlockCode.class);
    }



}
