# AI Model Benchmark Application

ExecuTorch 모델의 추론 성능을 측정하는 Android 애플리케이션입니다.
COCO 2017 validation 데이터셋을 사용하여 다양한 하드웨어 백엔드(CPU, NPU, GPU)에서의 추론 시간을 측정하고, 이미지별 추론 결과를 CSV 로그로 저장합니다.

## 기능

- COCO 2017 validation 데이터셋을 사용한 배치 추론
- **멀티 백엔드 지원**: CPU (XNNPACK), NPU (QNN, NNAPI, Samsung ENN), GPU (Vulkan, Qualcomm, Mali/OpenCL)
- **자동 하드웨어 감지**: Qualcomm Snapdragon, Samsung Exynos, MediaTek 칩셋 및 NPU 자동 감지
- **모델 선택**: 앱 내 에셋 모델, 외부 저장소 모델 (`Downloads/models/`), 커스텀 경로 선택 지원
- **기기 정보 표시**: 칩셋 정보 및 NPU 가용성 실시간 표시
- **CSV 로그 저장**: 이미지별 추론시간을 CSV 파일로 자동 저장 (`Downloads/AIBenchmark/`)
- 전체 추론 시간 측정
- 이미지당 평균 추론 시간 측정
- 실시간 진행 상황 표시
- Min/Max 추론 시간 통계
- FPS (초당 프레임 수) 계산

## 기술 스택

| 구성요소 | 기술 | 버전 |
|---------|------|------|
| 언어 | Kotlin | 2.2.10 |
| 빌드 시스템 | Gradle (AGP) | 9.0.0 |
| UI 프레임워크 | AndroidX + Material Design 3 | - |
| 비동기 처리 | Kotlin Coroutines | 1.7.3 |
| ML 프레임워크 | ExecuTorch | 1.0.0 |
| 뷰 바인딩 | ViewBinding | - |

## 요구 사항

- Android 8.0 (API 26) 이상 / Target SDK: Android 14 (API 34)
- **아키텍처: arm64-v8a 전용**
- 저장소 접근 권한 (읽기 + 쓰기)
- ExecuTorch 모델 파일 (`.pte`) - 사용자가 직접 준비
- COCO val2017 이미지 (기기에 미리 복사 필요)

## 설정

### 1. 모델 파일 준비

모델 파일(`.pte`)은 저장소에 포함되지 않으므로, 사용자가 직접 준비해야 합니다.

**방법 A: 앱 에셋에 포함**

`app/src/main/assets/` 폴더에 ExecuTorch 모델 파일(`.pte`)을 추가합니다:

```
app/src/main/assets/model.pte
```

**방법 B: 외부 저장소에서 로드**

기기의 `Downloads/models/` 폴더에 `.pte` 파일을 복사하면 앱에서 자동으로 스캔합니다:

```bash
adb push model.pte /storage/emulated/0/Download/models/
```

**지원 모델 사양:**
- 입력: 224x224 RGB 이미지, ImageNet 정규화 (mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
- 출력: COCO 80개 카테고리 다중 레이블 분류 (Sigmoid 활성화)
- 텐서 형식: CHW [1, 3, 224, 224]

**백엔드 자동 감지 규칙 (파일명 기반):**

| 파일명 패턴 | 감지 백엔드 |
|------------|-----------|
| `*_xnnpack.pte` | XNNPACK (CPU) |
| `*_qnn.pte`, `*_htp.pte` | QNN (Qualcomm NPU) |
| `*_qnn_gpu.pte` | QNN GPU (Qualcomm GPU) |
| `*_nnapi.pte` | NNAPI |
| `*_enn.pte`, `*_samsung_npu.pte` | Samsung ENN (Exynos NPU) |
| `*_opencl.pte`, `*_mali.pte` | Samsung GPU (OpenCL/Mali) |
| `*_vulkan.pte` | Vulkan (GPU) |
| 기타 | Portable (기본값) |

### 2. COCO 데이터셋 준비

COCO 2017 validation 이미지를 기기의 **내장 저장공간 Pictures 폴더**에 복사합니다:

```
내장 저장공간/Pictures/coco/val2017/
(실제 경로: /storage/emulated/0/Pictures/coco/val2017/)
```

PC에서 ADB를 사용하여 복사:

```bash
adb push data/coco/val2017 /storage/emulated/0/Pictures/coco/val2017
```

또는 파일 관리자 앱을 사용하여 `Pictures/coco/val2017` 폴더를 만들고 이미지를 복사합니다.

### 3. 빌드 및 실행

```bash
# Android Studio에서 열기
# 또는 명령줄에서:
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 사용 방법

1. 앱 실행
2. **모델 선택**: 드롭다운에서 에셋 모델 선택 또는 외부 경로 직접 입력
3. COCO 이미지 경로 확인 (기본값: 내장 저장공간 `Pictures/coco/val2017`)
4. 기기 정보 및 NPU 가용 여부 확인
5. "Start Benchmark" 버튼 클릭
6. 벤치마크 완료 후 결과 확인 및 CSV 로그 파일 경로 확인

## 출력 지표

### UI 결과 표시

| 지표 | 설명 |
|------|------|
| Total Time | 전체 벤치마크 소요 시간 |
| Inference Time | 순수 추론 시간 합계 |
| Avg per Image | 이미지당 평균 추론 시간 |
| Min Inference | 최소 추론 시간 |
| Max Inference | 최대 추론 시간 |
| FPS | 초당 처리 이미지 수 |

### CSV 로그 파일

벤치마크 완료 시 `Downloads/AIBenchmark/` 폴더에 CSV 파일이 자동 생성됩니다.

**파일명 규칙:** `{모델명}_{백엔드}_{타임스탬프}.csv`

**CSV 형식:**

```csv
# Model: resnet50_multilabel_ptq_xnnpack.pte
# Backend: CPU (XNNPACK)
# Date: 2026-03-17 14:30:25
image_index,image_name,inference_time_ms
1,000000000139.jpg,45
2,000000000285.jpg,42
3,000000000632.jpg,48
...

# Summary
# Total Images: 5000
# Total Time: 245.32 sec
# Avg Inference: 44 ms
# Min Inference: 38 ms
# Max Inference: 112 ms
# FPS: 22.73
```

**PC로 로그 파일 가져오기:**

```bash
adb pull /storage/emulated/0/Download/AIBenchmark/ ./benchmark_logs/
```

## 지원 백엔드

| 백엔드 | 설명 | 대상 칩셋 |
|--------|------|----------|
| XNNPACK | CPU 최적화 (기본값) | 모든 기기 |
| QNN | Qualcomm AI Engine (NPU) | Snapdragon |
| NNAPI | Android Neural Networks API | API 27+ 모든 기기 |
| SAMSUNG_ENN | Samsung Exynos NPU | Exynos |
| QNN_GPU | Qualcomm Adreno GPU | Snapdragon |
| SAMSUNG_GPU | Mali/Samsung GPU (OpenCL) | Exynos |
| VULKAN | GPU 가속 | Vulkan 지원 기기 |
| PORTABLE | 기본 이식성 모드 (최적화 없음) | 모든 기기 |

## 프로젝트 구조

```
android_benchmark/
├── .gitignore
├── README.md
├── build.gradle.kts                          # 루트 빌드 설정
├── settings.gradle.kts                       # 프로젝트 설정
├── gradle.properties                         # Gradle 속성
├── gradlew / gradlew.bat                     # Gradle Wrapper
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts                      # 앱 빌드 설정
    ├── proguard-rules.pro                    # ProGuard 규칙
    └── src/main/
        ├── AndroidManifest.xml               # 앱 매니페스트
        ├── java/com/example/aibenchmark/
        │   ├── MainActivity.kt               # 메인 UI 및 벤치마크 오케스트레이션
        │   ├── ModelBenchmark.kt             # ExecuTorch 모델 추론 엔진
        │   ├── BackendType.kt                # 하드웨어 백엔드 감지 및 관리
        │   └── BenchmarkLogger.kt            # CSV 로그 파일 생성 유틸리티
        └── res/
            ├── layout/
            │   └── activity_main.xml         # 메인 UI 레이아웃 (Material Design 3)
            ├── drawable/
            │   ├── ic_launcher_background.xml
            │   └── ic_launcher_foreground.xml
            ├── mipmap-anydpi-v26/
            │   ├── ic_launcher.xml
            │   └── ic_launcher_round.xml
            ├── values/
            │   ├── colors.xml                # 색상 리소스
            │   ├── strings.xml               # 문자열 리소스
            │   └── themes.xml                # Material Design 3 테마
            └── xml/
                ├── backup_rules.xml          # 백업 규칙
                └── data_extraction_rules.xml # 데이터 추출 규칙
```

> **참고:** `.pte` 모델 파일은 `.gitignore`에 의해 저장소에서 제외됩니다. `app/src/main/assets/` 폴더에 직접 추가해야 합니다.

## 의존성

| 라이브러리 | 버전 |
|-----------|------|
| ExecuTorch Android | `org.pytorch:executorch-android:1.0.0` |
| Kotlin Coroutines | `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3` |
| AndroidX Core KTX | `androidx.core:core-ktx:1.12.0` |
| AndroidX AppCompat | `androidx.appcompat:appcompat:1.6.1` |
| AndroidX Lifecycle | `androidx.lifecycle:lifecycle-runtime-ktx:2.7.0` |
| Material Design 3 | `com.google.android.material:material:1.11.0` |
| Android Gradle Plugin | `9.0.0` |
| Kotlin | `2.2.10` |

## 라이선스

학술 연구 목적으로 개발되었습니다.
