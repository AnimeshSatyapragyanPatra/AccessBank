import Foundation
import Speech
import AVFoundation
import Combine

enum VoiceRecognitionState {
    case idle
    case listening
    case result(String)
    case error(String)
}

class VoiceService: ObservableObject {
    @Published var state: VoiceRecognitionState = .idle

    private var recognizer: SFSpeechRecognizer?
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private let audioEngine = AVAudioEngine()
    private let synthesizer = AVSpeechSynthesizer()

    init() {
        // Prefer Indian English; fallback to default English
        recognizer = SFSpeechRecognizer(locale: Locale(identifier: "en-IN"))
            ?? SFSpeechRecognizer(locale: Locale(identifier: "en-US"))
    }

    // MARK: - Permissions

    func requestPermissions(completion: @escaping (Bool) -> Void) {
        SFSpeechRecognizer.requestAuthorization { authStatus in
            DispatchQueue.main.async {
                guard authStatus == .authorized else {
                    completion(false)
                    return
                }
                AVAudioSession.sharedInstance().requestRecordPermission { granted in
                    DispatchQueue.main.async { completion(granted) }
                }
            }
        }
    }

    // MARK: - Start listening

    func startListening() {
        guard let recognizer = recognizer, recognizer.isAvailable else {
            state = .error("Speech recognition not available.")
            return
        }

        stopListening()

        do {
            let session = AVAudioSession.sharedInstance()
            try session.setCategory(.record, mode: .measurement, options: .duckOthers)
            try session.setActive(true, options: .notifyOthersOnDeactivation)

            recognitionRequest = SFSpeechAudioBufferRecognitionRequest()
            guard let request = recognitionRequest else { return }
            request.shouldReportPartialResults = false
            request.requiresOnDeviceRecognition = false

            let inputNode = audioEngine.inputNode
            let format = inputNode.outputFormat(forBus: 0)

            inputNode.installTap(onBus: 0, bufferSize: 1024, format: format) { buffer, _ in
                request.append(buffer)
            }

            audioEngine.prepare()
            try audioEngine.start()
            state = .listening

            recognitionTask = recognizer.recognitionTask(with: request) { [weak self] result, error in
                if let result = result, result.isFinal {
                    let text = result.bestTranscription.formattedString
                    DispatchQueue.main.async { self?.state = .result(text) }
                    self?.stopListening()
                } else if let error = error {
                    DispatchQueue.main.async {
                        self?.state = .error("Could not understand. Please try again.")
                    }
                    self?.stopListening()
                }
            }

            // Auto-stop after 8 seconds silence
            DispatchQueue.main.asyncAfter(deadline: .now() + 8) { [weak self] in
                if case .listening = self?.state ?? .idle {
                    self?.stopListening()
                    self?.state = .error("No speech detected. Please try again.")
                }
            }

        } catch {
            state = .error("Microphone error: \(error.localizedDescription)")
        }
    }

    // MARK: - Stop listening

    func stopListening() {
        audioEngine.stop()
        audioEngine.inputNode.removeTap(onBus: 0)
        recognitionRequest?.endAudio()
        recognitionTask?.cancel()
        recognitionRequest = nil
        recognitionTask = nil
        try? AVAudioSession.sharedInstance().setActive(false)
        DispatchQueue.main.async { [weak self] in
            if case .listening = self?.state ?? .idle {
                self?.state = .idle
            }
        }
    }

    // MARK: - Text to Speech

    func speak(_ text: String, rate: Float = 0.48) {
        synthesizer.stopSpeaking(at: .immediate)
        let utterance = AVSpeechUtterance(string: text)
        utterance.voice = AVSpeechSynthesisVoice(language: "en-IN")
            ?? AVSpeechSynthesisVoice(language: "en-US")
        utterance.rate = rate
        utterance.pitchMultiplier = 1.0
        utterance.volume = 1.0
        synthesizer.speak(utterance)
    }

    func resetState() {
        state = .idle
    }
}
