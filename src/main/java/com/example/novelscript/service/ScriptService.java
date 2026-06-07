package com.example.novelscript.service;

import com.example.novelscript.entity.NovelRecord;

import java.util.List;
import java.util.Optional;

/**
 * 小说转剧本业务服务。
 */
public interface ScriptService {

    /**
     * 转换小说文本并保存历史记录。
     *
     * @param novelText 小说文本
     * @return 保存后的历史记录
     */
    NovelRecord convertAndSave(String novelText);

    /**
     * 查询最近五条历史记录。
     *
     * @return 历史记录列表
     */
    List<NovelRecord> listRecentRecords();

    /**
     * 按主键查询历史记录。
     *
     * @param id 主键
     * @return 历史记录
     */
    Optional<NovelRecord> findById(Long id);
}
