package cn.caijiajia.fundcore.service.gateway.obtaindata.base;

import cn.caijiajia.fundcore.BaseTest;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

@Ignore
public class ObtainDataAdaptorTest extends BaseTest {


    @Autowired
    private ObtainDataAdaptor obtainDataAdaptor;

    @Autowired
    private FeaturehubLabelAdaptor featurehubLabelAdaptor;

    @Test
    public void testObtainData() {
        DbKeyThreadlocalStore.setBankThreadLocal("DYBANK");
        Map<String, Object> params = Maps.newHashMap();
        params.put("uid", "9a581a51-c6db-43a4-8bac-33441a9cea5d");
        JSON rImagedataRGetLastFacePhoto = obtainDataAdaptor.obtainData(FeatureKeyConstant.IMAGE_DATA_LAST_FACE_PHOTO_KEY, params);
        System.out.println(JSON.toJSONString(rImagedataRGetLastFacePhoto));
    }

    @Test
    public void testFeature1() {
        String uid = "9a581a51-c6db-43a4-8bac-33441a9cea5d";
        String s = featurehubLabelAdaptor.obtainDataByFeaturehubV2("UID", uid, "clc_usr_reg_mob_prv");
        System.out.println(s);
    }
}