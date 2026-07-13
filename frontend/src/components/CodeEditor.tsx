import Editor from "@monaco-editor/react";

interface Props {
  value: string;
  language: string;
  onChange: (value: string) => void;
  height?: string;
}

// Maps our language codes to Monaco language identifiers.
const MONACO_LANG: Record<string, string> = {
  cpp: "cpp",
  java: "java",
  python: "python",
};

export default function CodeEditor({ value, language, onChange, height = "60vh" }: Props) {
  return (
    <div className="overflow-hidden rounded-lg border border-slate-800">
      <Editor
        height={height}
        theme="vs-dark"
        language={MONACO_LANG[language] ?? "plaintext"}
        value={value}
        onChange={(v) => onChange(v ?? "")}
        options={{
          fontSize: 14,
          minimap: { enabled: false },
          scrollBeyondLastLine: false,
          automaticLayout: true,
          tabSize: 4,
          fontFamily: "'JetBrains Mono', monospace",
        }}
      />
    </div>
  );
}
