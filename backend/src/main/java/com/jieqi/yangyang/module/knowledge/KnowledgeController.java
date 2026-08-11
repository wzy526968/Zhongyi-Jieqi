package com.jieqi.yangyang.module.knowledge;

import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.Result;
import com.jieqi.yangyang.module.knowledge.entity.TcmDietRecipe;
import com.jieqi.yangyang.module.knowledge.entity.TcmHerb;
import com.jieqi.yangyang.module.knowledge.vo.ConflictWarningVO;
import com.jieqi.yangyang.module.knowledge.vo.RecipeDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "知识库")
@RestController
@RequestMapping("/api/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeService service;

    @Operation(summary = "药材搜索（汉字/拼音/首字母/别名）")
    @GetMapping("/herbs")
    public Result<PageResult<TcmHerb>> herbs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer edible,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "12") Long size) {
        return Result.ok(service.searchHerbs(keyword, edible, page, size));
    }

    @Operation(summary = "药材详情")
    @GetMapping("/herbs/{id}")
    public Result<TcmHerb> herb(@PathVariable Long id) {
        return Result.ok(service.herbDetail(id));
    }

    @Operation(summary = "包含某药材的药膳")
    @GetMapping("/herbs/{id}/recipes")
    public Result<List<TcmDietRecipe>> herbRecipes(@PathVariable Long id) {
        return Result.ok(service.recipesByHerb(id));
    }

    @Operation(summary = "药膳搜索（可按节气筛选）")
    @GetMapping("/recipes")
    public Result<PageResult<TcmDietRecipe>> recipes(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long termId,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "12") Long size) {
        return Result.ok(service.searchRecipes(keyword, termId, page, size));
    }

    @Operation(summary = "药膳详情（含药材与节气）")
    @GetMapping("/recipes/{id}")
    public Result<RecipeDetailVO> recipe(@PathVariable Long id) {
        return Result.ok(service.recipeDetail(id));
    }

    @Operation(summary = "用药禁忌校验（十八反十九畏）")
    @PostMapping("/check-conflict")
    public Result<List<ConflictWarningVO>> checkConflict(@RequestBody Map<String, List<Long>> body) {
        return Result.ok(service.checkConflict(body.get("herbIds")));
    }
}
