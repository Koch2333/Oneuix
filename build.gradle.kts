plugins {
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.binary.compatibility.validator)
}

// 公开 API 快照：apiDump 生成 <module>/api/<module>.api，apiCheck（随 check 运行）在 API 变化未同步快照时失败。
apiValidation {
    ignoredProjects += "sample"
}
