#!/system/bin/sh
dumpsys activity activities | grep -m 1 -E "mResumedActivity|topResumedActivity"
