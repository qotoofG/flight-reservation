#!/bin/bash

# Parallel booking concurrency tests.
#
# Usage:
#   ./scripts/concurrency/parallel-booking-test.sh last-seat FLIGHT_ID
#   ./scripts/concurrency/parallel-booking-test.sh same-passport FLIGHT_ID
#
# Optional:
#   BASE_URL=http://localhost:8080

set -u

BASE_URL="${BASE_URL:-http://localhost:8080}"
MODE="${1:-}"
FLIGHT_ID="${2:-}"

if [[ -z "$MODE" || -z "$FLIGHT_ID" ]]; then
    echo "Usage:"
    echo "  $0 last-seat FLIGHT_ID"
    echo "  $0 same-passport FLIGHT_ID"
    exit 1
fi

if [[ "$MODE" != "last-seat" && "$MODE" != "same-passport" ]]; then
    echo "ERROR: Mode must be last-seat or same-passport."
    exit 1
fi

if ! [[ "$FLIGHT_ID" =~ ^[0-9]+$ ]]; then
    echo "ERROR: Flight ID must be a positive numeric ID."
    exit 1
fi

if ! command -v curl >/dev/null 2>&1; then
    echo "ERROR: curl is not installed."
    exit 1
fi

RUN_ID="$(date +%s)-$$"
PASSPORT_SUFFIX="$(printf '%08X' "$(date +%s)")"

TEMP_DIR="$(mktemp -d)"

trap 'rm -rf "$TEMP_DIR"' EXIT

SHARED_PASSPORT="P${PASSPORT_SUFFIX}"

send_booking() {
    local customer="$1"
    local passport="$2"

    local email="${customer}-${RUN_ID}@example.com"
    local response_file="${TEMP_DIR}/${customer}.json"
    local status_file="${TEMP_DIR}/${customer}.status"

    local payload

    payload=$(cat <<EOF
{
    "flightId": ${FLIGHT_ID},
    "flightClass": "ECONOMY",
    "contactEmail": "${email}",
    "contactPhoneNumber": "+12145550100",
    "passengers": [
        {
            "firstName": "Concurrency",
            "lastName": "${customer}",
            "dateOfBirth": "1995-05-15",
            "passportNumber": "${passport}"
        }
    ]
}
EOF
)

    local status

    status=$(curl -sS \
        --connect-timeout 5 \
        --max-time 30 \
        -X POST "${BASE_URL}/bookings" \
        -H "Content-Type: application/json" \
        -d "$payload" \
        -o "$response_file" \
        -w "%{http_code}")

    echo "$status" > "$status_file"
}

echo "========================================"
echo "PARALLEL BOOKING CONCURRENCY TEST"
echo "========================================"
echo "Mode:       $MODE"
echo "Flight ID:  $FLIGHT_ID"
echo "Base URL:   $BASE_URL"
echo "Run ID:     $RUN_ID"
echo
echo "Starting two booking requests concurrently..."
echo

if [[ "$MODE" == "last-seat" ]]; then
    send_booking "CustomerA" "A${PASSPORT_SUFFIX}" &
    PID_A=$!

    send_booking "CustomerB" "B${PASSPORT_SUFFIX}" &
    PID_B=$!
else
    send_booking "CustomerA" "$SHARED_PASSPORT" &
    PID_A=$!

    send_booking "CustomerB" "$SHARED_PASSPORT" &
    PID_B=$!
fi

wait "$PID_A"
RESULT_A=$?

wait "$PID_B"
RESULT_B=$?

echo "===== CUSTOMER A ====="
echo "HTTP status: $(cat "$TEMP_DIR/CustomerA.status" 2>/dev/null || echo "No response")"
cat "$TEMP_DIR/CustomerA.json" 2>/dev/null || true
echo
echo

echo "===== CUSTOMER B ====="
echo "HTTP status: $(cat "$TEMP_DIR/CustomerB.status" 2>/dev/null || echo "No response")"
cat "$TEMP_DIR/CustomerB.json" 2>/dev/null || true
echo
echo

STATUS_A="$(cat "$TEMP_DIR/CustomerA.status" 2>/dev/null || echo "000")"
STATUS_B="$(cat "$TEMP_DIR/CustomerB.status" 2>/dev/null || echo "000")"

echo "===== TEST RESULT ====="

if [[ "$RESULT_A" -ne 0 || "$RESULT_B" -ne 0 ]]; then
    echo "FAIL: At least one curl request failed."
    exit 1
fi

if [[ "$MODE" == "last-seat" || "$MODE" == "same-passport" ]]; then
    if [[ "$STATUS_A" == "201" && "$STATUS_B" == "409" ]] ||
       [[ "$STATUS_A" == "409" && "$STATUS_B" == "201" ]]; then
        echo "PASS: Exactly one request succeeded (201) and one was rejected (409)."
        exit 0
    fi
fi

echo "FAIL: Expected one HTTP 201 and one HTTP 409."
echo "Actual statuses: Customer A = $STATUS_A, Customer B = $STATUS_B"
exit 1
