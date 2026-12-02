#include "SecurityQueue.hpp"
#include <chrono>
#include <algorithm>

namespace nutriscan {

SecurityQueue& SecurityQueue::getInstance() {
    static SecurityQueue instance;
    return instance;
}

std::string SecurityQueue::sanitizePayload(const std::string& input) {
    if (input.empty()) return "";

    std::string sanitized = input;

    // Pattern 1: Strip adversarial AI prompt injection tokens
    std::regex injectionPattern(
        R"((ignore previous instructions|system prompt|you are now|dan mode|bypass filters|sudo mode|<script>|</script>|DROP TABLE|UNION SELECT))",
        std::regex_constants::icase
    );
    sanitized = std::regex_replace(sanitized, injectionPattern, "[REDACTED_BY_SHIELD]");

    // Pattern 2: Strip unprintable and high control characters (prevent buffer exploit payloads)
    sanitized.erase(std::remove_if(sanitized.begin(), sanitized.end(), [](unsigned char c) {
        return (c < 32 && c != '\n' && c != '\r' && c != '\t') || c == 127;
    }), sanitized.end());

    // Pattern 3: Limit max payload length to 8192 chars to prevent memory DOS
    if (sanitized.length() > 8192) {
        sanitized = sanitized.substr(0, 8192);
    }

    return sanitized;
}

bool SecurityQueue::enqueueScan(const std::string& id, const std::string& payload) {
    std::lock_guard<std::mutex> lock(mMutex);
    
    // Prevent unbounded memory growth: cap at 100 queued frames
    if (mQueue.size() >= 100) {
        return false;
    }

    auto now = std::chrono::duration_cast<std::chrono::milliseconds>(
        std::chrono::system_clock::now().time_since_epoch()
    ).count();

    std::string safeText = sanitizePayload(payload);
    mQueue.push({id, safeText, static_cast<long>(now)});
    return true;
}

bool SecurityQueue::dequeueScan(ScanTask& outTask) {
    std::lock_guard<std::mutex> lock(mMutex);
    if (mQueue.empty()) {
        return false;
    }
    outTask = mQueue.front();
    mQueue.pop();
    return true;
}

size_t SecurityQueue::getPendingCount() {
    std::lock_guard<std::mutex> lock(mMutex);
    return mQueue.size();
}

} // namespace nutriscan
