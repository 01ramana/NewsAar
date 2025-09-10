cmake_minimum_required(VERSION 3.22.1)

project("native-security")

add_library(
        # Sets the name of the library.
        newsaar

        # Sets the library as a shared library.
        SHARED

        # Provides a relative path to your source file(s).
        newsaar.cpp
)

# Searches for a specified prebuilt library and stores the path as a variable.
find_library(
        # Sets the name of the path variable.
        log-lib

        # Specifies the name of the NDK library that you want CMake to locate.
        log
)

# Specifies libraries CMake should link to your target library.
target_link_libraries(
        # Specifies the target library.
        newsaar

        # Links the target library to the log library included in the NDK.
        ${log-lib}
)