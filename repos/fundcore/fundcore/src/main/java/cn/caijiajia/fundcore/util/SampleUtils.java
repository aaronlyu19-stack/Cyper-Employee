package cn.caijiajia.fundcore.util;

import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 抽样工具类
 *
 * @author wangyue
 */
public class SampleUtils {

    private SampleUtils() {
    }

    /**
     * 从min - max之间取出总数为items的随机数
     */
    public static List<Integer> getRandomId(int min, int max, int items) {
        List<Integer> ids = Lists.newArrayList();
        while (ids.size() < items) {
            int randomId = ThreadLocalRandom.current().nextInt(max - min) + min;
            if (!ids.contains(randomId)) {
                ids.add(randomId);
            }
        }
        ids.sort(Comparator.comparingInt(x -> x));
        return ids;
    }

    /**
     * 从给定的list中做数据抽样
     * 步骤:
     * 1:将原数据分 m 份,
     * 2:取得每份的最小index和最大index
     * 3:从最小index到最大index之间取sampleTotal个
     * 4:从原list中取出对应的id数据
     *
     * @param srcData     源数据
     * @param sampleTotal 抽样的总数
     * @param splitCopies 将原数据拆分的份数
     */
    public static <T> List<T> sampleData(List<T> srcData, int splitCopies, int sampleTotal) {
        if (splitCopies <= 0) {
            splitCopies = 1;
        }
        //从每份中抽取的数据,数据总数将等于sampleTotal
        int items = sampleTotal / splitCopies;
        //用于保存最终的抽样结果
        List<T> filterRes = Lists.newArrayList();
        //对list做拆分
        ListSplit<T> listSplit = new ListSplit<>();

        List<List<T>> splitRes = listSplit.split(srcData, splitCopies);

        //初始化第一份List的最小下标
        int preListSize = 0;
        for (int i = 0; i < splitCopies; i++) {
            //取出拆分后的list单元
            List<T> listBlock = splitRes.get(i);
            //取到排序后的抽样数据id
            List<Integer> ids = getRandomId(preListSize, listBlock.size(), items);
            //取出list 下标id对应的值
            ids.forEach(id -> filterRes.add(srcData.get(id)));
            //重新初始化list的最小下标
            preListSize = preListSize + listBlock.size();
        }
        return filterRes;
    }

    public static void main(String[] args) {

        System.out.println(getRandomId(90, 95, 6).toString());

//        List<StagePlan> data = Lists.newArrayList();
//        for (int i = 0; i < 1004; i++) {
//            StagePlan plan = new StagePlan();
//            plan.setId(i);
//            plan.setStageOrderNo("orderNo" + i);
//            data.add(plan);
//        }
//        sampleData(data, 10, 100);
//        List<StagePlan> list = sampleData(data, 1, 100);
//        System.out.println(list.size());
//        System.out.println(list.toString());
    }

}

class ListSplit<T> {

    public List<List<T>> split(List<T> originList, int num) {
        List<List<T>> eList = new ArrayList<>();
        List<T> gList;
        int size = (originList.size()) / num;
        int size2 = (originList.size()) % num;
        int j;
        int xx = 0;
        for (int i = 0; i < num; i++) {
            gList = new ArrayList<>();

            for (j = xx; j < (size + xx); j++) {
                gList.add(originList.get(j));
            }
            xx = j;
            eList.add(gList);
        }
        if (size2 != 0) {
            gList = new ArrayList<>();
            for (int y = 1; y < size2 + 1; y++) {
                gList.add(originList.get(originList.size() - y));
            }
            eList.add(gList);
        }
        return eList;
    }

}
