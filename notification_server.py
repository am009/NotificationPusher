from flask import Flask, request, jsonify
from datetime import datetime

app = Flask(__name__)

@app.route('/on-notification', methods=['POST'])
def receive_notification():
    try:
        # Get JSON data from request
        data = request.get_json()

        # Print notification details
        print("\n" + "="*50)
        print("Notification Received")
        print("="*50)
        print(f"Time: {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        print(f"Package: {data.get('package', 'N/A')}")
        print(f"Title: {data.get('title', 'N/A')}")
        print(f"Content: {data.get('content', 'N/A')}")
        print(f"Timestamp: {data.get('timestamp', 'N/A')}")
        print("="*50 + "\n")

        # Return success response
        return jsonify({"status": "success", "message": "Notification received"}), 200

    except Exception as e:
        print(f"Error processing notification: {e}")
        return jsonify({"status": "error", "message": str(e)}), 500

@app.route('/health', methods=['GET'])
def health_check():
    return jsonify({"status": "ok", "message": "Server is running"}), 200

if __name__ == '__main__':
    print("Starting Notification Receiver Server...")
    print("Server will listen on http://0.0.0.0:5000")
    print("Endpoint: http://0.0.0.0:5000/on-notification")
    print("-" * 50)
    app.run(host='0.0.0.0', port=5000, debug=True)
