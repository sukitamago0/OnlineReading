package com.example.poject_a.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;

import java.util.ArrayList;
import java.util.List;

public class CopyUtil {

    //单体复制

    public static <T> T copy(Object source,Class<T> clazz){
        if (source==null){
            return null;
        }
        T obj = null;

        try {
            obj=clazz.newInstance();
        } catch (InstantiationException e) {
            e.printStackTrace();
            return null;
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        BeanUtil.copyProperties(source,obj);
        return obj;
    }

    //列表复制
    public static <T> List<T> copyList(List source, Class<T> clazz){
        List<T> target = new ArrayList<>();
        if (!CollectionUtil.isEmpty(source)){
            for (Object c:source){
                T obj = copy(c,clazz);
                target.add(obj);
            }
        }
        return target;
    }
}

