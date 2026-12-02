#ifndef NUTRISCAN_SECURITY_QUEUE_HPP
#define NUTRISCAN_SECURITY_QUEUE_HPP

#include <string>
#include <queue>
#include <mutex>
#include <regex>

namespace nutriscan {

struct ScanTask {
    std::string scanId;
    std::string rawPayload;
    long timestamp;
};

class SecurityQueue {
public:
    static SecurityQueue& getInstance();

    // Sanitizes extracted OCR / barcode text against prompt injection attacks
    std::string sanitizePayload(const std::string& input);

    // Enqueue scan task safely
    bool enqueueScan(const std::string& id, const std::string& payload);

    // Dequeue next verified safe payload
    bool dequeueScan(ScanTask& outTask);

    // Get current queue depth
    size_t getPendingCount();

private:
    SecurityQueue() = default;
    ~SecurityQueue() = default;
    SecurityQueue(const SecurityQueue&) = delete;
    SecurityQueue& operator=(const SecurityQueue&) = delete;

    std::queue<ScanTask> mQueue;
    std::mutex mMutex;
};

} // namespace nutriscan

#endif // NUTRISCAN_SECURITY_QUEUE_HPP
