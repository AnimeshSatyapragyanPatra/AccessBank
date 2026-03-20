import SwiftUI

struct AccessibilityScreen: View {
    @EnvironmentObject var accessibilityVM: AccessibilityViewModel

    private var state: AccessibilityState { accessibilityVM.state }

    var body: some View {
        NavigationStack {
            ZStack {
                Color.accessNavy.ignoresSafeArea()

                ScrollView(showsIndicators: false) {
                    VStack(alignment: .leading, spacing: 24) {

                        // PWD badge
                        HStack(spacing: 10) {
                            Image(systemName: "figure.roll")
                                .foregroundColor(.accessBlue)
                            Text("PWD mode enabled")
                                .font(.system(size: 14, weight: .medium))
                                .foregroundColor(.accessBlue)
                            Spacer()
                            Text("ACTIVE")
                                .font(.system(size: 11, weight: .medium, design: .monospaced))
                                .foregroundColor(.accessBlue)
                                .padding(.horizontal, 10)
                                .padding(.vertical, 4)
                                .background(Color.accessBlue.opacity(0.15))
                                .cornerRadius(20)
                        }
                        .padding(14)
                        .background(Color.accessNavyLight)
                        .cornerRadius(16)
                        .overlay(
                            RoundedRectangle(cornerRadius: 16)
                                .stroke(Color.accessBlue.opacity(0.3), lineWidth: 1)
                        )

                        // Voice assistant
                        sectionCard(title: "Voice assistant") {
                            AccessibilityToggleRow(
                                label: "Enable voice commands",
                                description: "Say commands to navigate and pay",
                                value: Binding(get: { state.voiceAssistantEnabled },
                                               set: { _ in }),
                                onChange: accessibilityVM.setVoiceEnabled
                            )
                            voiceDemo
                        }

                        // Display
                        sectionCard(title: "Display") {
                            // Text size
                            VStack(alignment: .leading, spacing: 8) {
                                Text("Text size")
                                    .font(.system(size: 15, weight: .medium))
                                    .foregroundColor(.white)
                                Text("Adjusts all text throughout the app")
                                    .font(.system(size: 12))
                                    .foregroundColor(.accessMuted)
                                HStack(spacing: 10) {
                                    ForEach(TextSizeOption.allCases, id: \.self) { size in
                                        Button(action: { accessibilityVM.setTextSize(size) }) {
                                            Text("A")
                                                .font(.system(size: size == .small ? 13 : size == .medium ? 17 : 22, weight: .medium))
                                                .frame(width: 52, height: 44)
                                                .background(
                                                    state.textSize == size
                                                    ? Color.accessBlue
                                                    : Color.accessNavy
                                                )
                                                .foregroundColor(
                                                    state.textSize == size ? .black : .accessMuted
                                                )
                                                .cornerRadius(10)
                                                .overlay(
                                                    RoundedRectangle(cornerRadius: 10)
                                                        .stroke(Color.white.opacity(0.1), lineWidth: 0.5)
                                                )
                                        }
                                        .accessibilityLabel("\(size.label) text size\(state.textSize == size ? ", selected" : "")")
                                    }
                                }
                            }
                            .padding(.vertical, 8)

                            Divider().background(Color.white.opacity(0.07))

                            AccessibilityToggleRow(
                                label: "High contrast",
                                description: "Increases text and UI visibility",
                                value: Binding(get: { state.highContrast }, set: { _ in }),
                                onChange: accessibilityVM.setHighContrast
                            )
                            Divider().background(Color.white.opacity(0.07))
                            AccessibilityToggleRow(
                                label: "Reduce motion",
                                description: "Limits animations and transitions",
                                value: Binding(get: { state.reduceMotion }, set: { _ in }),
                                onChange: accessibilityVM.setReduceMotion
                            )
                        }

                        // Input
                        sectionCard(title: "Input & interaction") {
                            AccessibilityToggleRow(
                                label: "One-tap confirm",
                                description: "Skip double-tap for payments",
                                value: Binding(get: { state.oneTapConfirm }, set: { _ in }),
                                onChange: accessibilityVM.setOneTapConfirm
                            )
                            Divider().background(Color.white.opacity(0.07))
                            AccessibilityToggleRow(
                                label: "Large tap targets",
                                description: "Bigger buttons — easier for motor impairment",
                                value: Binding(get: { state.largeTapTargets }, set: { _ in }),
                                onChange: accessibilityVM.setLargeTapTargets
                            )
                            Divider().background(Color.white.opacity(0.07))
                            AccessibilityToggleRow(
                                label: "Screen reader support",
                                description: "Audio feedback on every tap",
                                value: Binding(get: { state.screenReader }, set: { _ in }),
                                onChange: accessibilityVM.setScreenReader
                            )
                        }

                        // Language
                        sectionCard(title: "Language & region") {
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Voice language")
                                        .font(.system(size: 15, weight: .medium))
                                        .foregroundColor(.white)
                                    Text("Used for speech recognition and TTS")
                                        .font(.system(size: 12))
                                        .foregroundColor(.accessMuted)
                                }
                                Spacer()
                                Text("English (India)")
                                    .font(.system(size: 13))
                                    .foregroundColor(.accessBlue)
                            }
                            .padding(.vertical, 8)
                        }

                        Spacer(minLength: 40)
                    }
                    .padding(16)
                }
            }
            .navigationTitle("Accessibility")
            .navigationBarTitleDisplayMode(.large)
            .toolbarColorScheme(.dark, for: .navigationBar)
        }
    }

    @ViewBuilder
    private func sectionCard<Content: View>(
        title: String,
        @ViewBuilder content: () -> Content
    ) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Text(title.uppercased())
                .font(.system(size: 11, weight: .medium, design: .monospaced))
                .foregroundColor(.accessMuted)
                .kerning(0.5)
                .padding(.bottom, 10)

            VStack(spacing: 0) {
                content()
            }
            .padding(14)
            .background(Color.accessNavyLight)
            .cornerRadius(16)
            .overlay(
                RoundedRectangle(cornerRadius: 16)
                    .stroke(Color.white.opacity(0.07), lineWidth: 0.5)
            )
        }
    }

    private var voiceDemo: some View {
        VStack(alignment: .leading, spacing: 6) {
            Divider().background(Color.white.opacity(0.07))
            Text("Voice command examples")
                .font(.system(size: 12))
                .foregroundColor(.accessMuted)
                .padding(.top, 4)
            ForEach([
                "\"Check my balance\"",
                "\"Pay 500 to Sneha\"",
                "\"Show last 5 transactions\"",
                "\"Pay electricity bill\""
            ], id: \.self) { cmd in
                HStack(spacing: 6) {
                    Image(systemName: "mic.fill")
                        .font(.system(size: 11))
                        .foregroundColor(.accessBlue)
                    Text(cmd)
                        .font(.system(size: 13, design: .monospaced))
                        .foregroundColor(.white.opacity(0.7))
                }
            }
        }
    }
}
