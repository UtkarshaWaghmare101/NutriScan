cmake_minimum_required(VERSION 3.22.1)

project("nutriscan_native")

add_library(
    nutriscan_native
    SHARED
    native-lib.cpp
    SecurityQueue.cpp
    NutriScorer.cpp
)

find_library(
    log-lib
    log
)

target_link_libraries(
    nutriscan_native
    ${log-lib}
)
