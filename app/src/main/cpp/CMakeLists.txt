cmake_minimum_required(VERSION 3.4.1)
add_definitions(-std=c++11)
add_library( # Specifies the name of the library.
             ding-lib

             # Sets the library as a shared library.
             SHARED

             # Provides a relative path to your source file(s).
             src/main/cpp/ding-lib.cpp )
