package com.example.novelscript.service;

import com.example.novelscript.entity.NovelRecord;
import com.example.novelscript.entity.AiScriptResult;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 小说转剧本业务服务实现。
 */
@Service
@RequiredArgsConstructor
public class ScriptServiceImpl implements ScriptService {

    private static final int RECENT_LIMIT = 5;

    private final JdbcTemplate jdbcTemplate;

    private final AiScriptEngine aiScriptEngine;

    private final RowMapper<NovelRecord> novelRecordRowMapper = (resultSet, rowNum) -> NovelRecord.builder()
            .id(resultSet.getLong("id"))
            .originalText(resultSet.getString("original_text"))
            .scriptText(resultSet.getString("script_text"))
            .roles(resultSet.getString("roles"))
            .scenes(resultSet.getString("scenes"))
            .analysisSummary(resultSet.getString("analysis_summary"))
            .engineName(resultSet.getString("engine_name"))
            .confidenceScore(resultSet.getInt("confidence_score"))
            .dialogueCount(resultSet.getInt("dialogue_count"))
            .narrationCount(resultSet.getInt("narration_count"))
            .createTime(resultSet.getTimestamp("create_time").toLocalDateTime())
            .build();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public NovelRecord convertAndSave(String novelText) {
        if (!StringUtils.hasText(novelText)) {
            throw new IllegalArgumentException("小说文本不能为空");
        }

        AiScriptResult aiScriptResult = aiScriptEngine.generateScript(novelText);
        LocalDateTime createTime = LocalDateTime.now();

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    """
                            INSERT INTO novel_record(
                                original_text, script_text, roles, scenes,
                                analysis_summary, engine_name, confidence_score,
                                dialogue_count, narration_count, create_time
                            )
                            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                            """,
                    Statement.RETURN_GENERATED_KEYS
            );
            preparedStatement.setString(1, novelText);
            preparedStatement.setString(2, aiScriptResult.getScriptText());
            preparedStatement.setString(3, String.join("、", aiScriptResult.getRoles()));
            preparedStatement.setString(4, String.join("、", aiScriptResult.getScenes()));
            preparedStatement.setString(5, aiScriptResult.getAnalysisSummary());
            preparedStatement.setString(6, aiScriptResult.getEngineName());
            preparedStatement.setInt(7, aiScriptResult.getConfidenceScore());
            preparedStatement.setInt(8, aiScriptResult.getDialogueCount());
            preparedStatement.setInt(9, aiScriptResult.getNarrationCount());
            preparedStatement.setObject(10, createTime);
            return preparedStatement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        return NovelRecord.builder()
                .id(key == null ? null : key.longValue())
                .originalText(novelText)
                .scriptText(aiScriptResult.getScriptText())
                .roles(String.join("、", aiScriptResult.getRoles()))
                .scenes(String.join("、", aiScriptResult.getScenes()))
                .analysisSummary(aiScriptResult.getAnalysisSummary())
                .engineName(aiScriptResult.getEngineName())
                .confidenceScore(aiScriptResult.getConfidenceScore())
                .dialogueCount(aiScriptResult.getDialogueCount())
                .narrationCount(aiScriptResult.getNarrationCount())
                .createTime(createTime)
                .build();
    }

    @Override
    public List<NovelRecord> listRecentRecords() {
        return jdbcTemplate.query(
                """
                        SELECT id, original_text, script_text, roles, scenes,
                               analysis_summary, engine_name, confidence_score,
                               dialogue_count, narration_count, create_time
                        FROM novel_record
                        ORDER BY create_time DESC
                        LIMIT ?
                        """,
                novelRecordRowMapper,
                RECENT_LIMIT
        );
    }

    @Override
    public Optional<NovelRecord> findById(Long id) {
        List<NovelRecord> records = jdbcTemplate.query(
                """
                        SELECT id, original_text, script_text, roles, scenes,
                               analysis_summary, engine_name, confidence_score,
                               dialogue_count, narration_count, create_time
                        FROM novel_record
                        WHERE id = ?
                        """,
                novelRecordRowMapper,
                id
        );
        return records.stream().findFirst();
    }
}
