import { useRef, useState } from "react";
import type { FormEvent } from "react";
import { askQuestion, cancelLeaveRequest, confirmLeaveRequest, getConversationMessages, getPendingLeaveRequests, listConversations, login, register, uploadDocument } from "./api";
import type { AuthResponse, ChatResponse, ConversationSummary, DocumentUploadResponse, PendingLeaveRequest } from "./api";

type AuthMode = "login" | "register";
type Message = {
  id: string | number;
  role: "user" | "assistant";
  text: string;
  citations?: ChatResponse["citations"];
};

export default function App() {
  const [session, setSession] = useState<AuthResponse | null>(null);
  const [authMode, setAuthMode] = useState<AuthMode>("login");
  const [organizationName, setOrganizationName] = useState("");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [authBusy, setAuthBusy] = useState(false);
  const [chatBusy, setChatBusy] = useState(false);
  const [uploadBusy, setUploadBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [question, setQuestion] = useState("");
  const [messages, setMessages] = useState<Message[]>([]);
  const [conversations, setConversations] = useState<ConversationSummary[]>([]);
  const [activeConversationId, setActiveConversationId] = useState<string | null>(null);
  const [historyBusy, setHistoryBusy] = useState(false);\n  const [pendingLeaveRequests, setPendingLeaveRequests] = useState<PendingLeaveRequest[]>([]);\n  const [pendingActionBusyId, setPendingActionBusyId] = useState<string | null>(null);
  const [uploadedDocument, setUploadedDocument] = useState<DocumentUploadResponse | null>(null);
  const fileInput = useRef<HTMLInputElement>(null);

  async function submitAuth(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError("");
    setNotice("");
    setAuthBusy(true);
    try {
      const result = authMode === "register"
        ? await register({ organizationName, fullName, email, password })
        : await login({ email, password });
      setSession(result);
      setPassword("");
      setMessages([]);
      setActiveConversationId(null);
      setConversations(await listConversations(result.accessToken));\n      setPendingLeaveRequests(await getPendingLeaveRequests(result.accessToken));
      setNotice("You're signed in. Upload a company PDF or ask a question.");
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Authentication failed.");
    } finally {
      setAuthBusy(false);
    }
  }

  async function submitUpload(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const file = fileInput.current?.files?.[0];
    if (!file || !session) return;
    setError("");
    setNotice("");
    setUploadBusy(true);
    setUploadedDocument(null);
    try {
      const result = await uploadDocument(file, session.accessToken);
      setUploadedDocument(result);
      if (result.status === "INDEXED") {
        setNotice(`${result.filename} is indexed and ready for questions.`);
      } else {
        setError("The PDF was saved, but embedding failed. Check the backend API key and server logs.");
      }
      if (fileInput.current) fileInput.current.value = "";
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Document upload failed.");
    } finally {
      setUploadBusy(false);
    }
  }

  async function submitQuestion(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const message = question.trim();
    if (!message || !session || chatBusy) return;
    const userMessage: Message = { id: Date.now(), role: "user", text: message };
    setMessages(current => [...current, userMessage]);
    setQuestion("");
    setError("");
    setChatBusy(true);
    try {
      const result = await askQuestion(message, session.accessToken, activeConversationId ?? undefined);
      setActiveConversationId(result.conversationId);
      setMessages(current => [...current, {
        id: Date.now() + 1,
        role: "assistant",
        text: result.answer,
        citations: result.citations
      }]);
      setConversations(await listConversations(session.accessToken));\n      setPendingLeaveRequests(await getPendingLeaveRequests(session.accessToken));
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "The question could not be answered.");
    } finally {
      setChatBusy(false);
    }
  }

  async function openConversation(conversationId: string) {
    if (!session) return;
    setHistoryBusy(true);
    setError("");
    try {
      const history = await getConversationMessages(conversationId, session.accessToken);
      setActiveConversationId(conversationId);
      setMessages(history.map(item => ({
        id: item.id,
        role: item.role === "USER" ? "user" : "assistant",
        text: item.content,
        citations: item.citations
      })));
    } catch (exception) {
      setError(exception instanceof Error ? exception.message : "Conversation history could not be loaded.");
    } finally {
      setHistoryBusy(false);
    }
  }

  async function confirmPendingLeave(id: string) {\n    if (!session || pendingActionBusyId) return;\n    setPendingActionBusyId(id);\n    setError("");\n    try {\n      const result = await confirmLeaveRequest(id, session.accessToken);\n      setPendingLeaveRequests(await getPendingLeaveRequests(session.accessToken));\n      setNotice("Leave request submitted for manager review.");\n      setActiveConversationId(activeConversationId);\n    } catch (exception) {\n      setError(exception instanceof Error ? exception.message : "Leave request confirmation failed.");\n    } finally {\n      setPendingActionBusyId(null);\n    }\n  }\n\n  async function cancelPendingLeave(id: string) {\n    if (!session || pendingActionBusyId) return;\n    setPendingActionBusyId(id);\n    setError("");\n    try {\n      await cancelLeaveRequest(id, session.accessToken);\n      setPendingLeaveRequests(await getPendingLeaveRequests(session.accessToken));\n    } catch (exception) {\n      setError(exception instanceof Error ? exception.message : "Leave request cancellation failed.");\n    } finally {\n      setPendingActionBusyId(null);\n    }\n  }\n\n  function startNewConversation() {
    setActiveConversationId(null);
    setMessages([]);
    setQuestion("");
    setError("");
  }

  function signOut() {
    setSession(null);
    setMessages([]);
    setConversations([]);\n    setPendingLeaveRequests([]);
    setActiveConversationId(null);
    setUploadedDocument(null);
    setQuestion("");
    setNotice("");
    setError("");
  }

  if (!session) {
    return (
      <main className="auth-shell">
        <section className="auth-aside">
          <div className="brand">
            <span className="brand-mark">W</span>
            <span>workmind<span className="brand-ai">.ai</span></span>
          </div>
          <div className="auth-message">
            <span className="eyebrow">COMPANY KNOWLEDGE, CONNECTED</span>
            <h1>Answers are already in your company.</h1>
            <p>Bring internal documents together and give your team a reliable assistant that answers with sources, not guesses.</p>
            <div className="feature-list">
              <div><span className="feature-check">✓</span><span>Grounded answers from your documents</span></div>
              <div><span className="feature-check">✓</span><span>Page-level source citations</span></div>
              <div><span className="feature-check">✓</span><span>Private organization workspaces</span></div>
            </div>
          </div>
          <span className="aside-foot">A focused knowledge workspace for modern teams.</span>
        </section>

        <section className="auth-panel">
          <div className="auth-card">
            <div className="mobile-brand brand">
              <span className="brand-mark">W</span>
              <span>workmind<span className="brand-ai">.ai</span></span>
            </div>
            <span className="eyebrow">{authMode === "login" ? "WELCOME BACK" : "GET STARTED"}</span>
            <h2>{authMode === "login" ? "Sign in to WorkMind" : "Create your workspace"}</h2>
            <p className="muted">{authMode === "login" ? "Continue to your organization's knowledge." : "Your first account becomes the workspace Owner."}</p>
            <form onSubmit={submitAuth} className="auth-form">
              {authMode === "register" && (
                <>
                  <label>
                    Organization name
                    <input value={organizationName} onChange={event => setOrganizationName(event.target.value)} required minLength={2} maxLength={120} placeholder="Acme Inc." />
                  </label>
                  <label>
                    Your name
                    <input value={fullName} onChange={event => setFullName(event.target.value)} required minLength={2} maxLength={120} placeholder="Alex Morgan" />
                  </label>
                </>
              )}
              <label>
                Work email
                <input type="email" value={email} onChange={event => setEmail(event.target.value)} required maxLength={254} placeholder="you@company.com" autoComplete="email" />
              </label>
              <label>
                Password
                <input type="password" value={password} onChange={event => setPassword(event.target.value)} required minLength={authMode === "register" ? 12 : 1} maxLength={72} placeholder={authMode === "register" ? "At least 12 characters" : "Your password"} autoComplete={authMode === "register" ? "new-password" : "current-password"} />
              </label>
              {error && <div className="alert error">{error}</div>}
              <button className="primary-button full-button" disabled={authBusy}>
                {authBusy ? "Please wait..." : authMode === "login" ? "Sign in" : "Create workspace"}
              </button>
            </form>
            <p className="switch-auth">
              {authMode === "login" ? "New to WorkMind?" : "Already have an account?"}
              <button type="button" className="text-button" onClick={() => { setAuthMode(authMode === "login" ? "register" : "login"); setError(""); }}>
                {authMode === "login" ? "Create a workspace" : "Sign in"}
              </button>
            </p>
            <span className="auth-legal">By continuing, you agree to use your organization's data responsibly.</span>
          </div>
        </section>
      </main>
    );
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand sidebar-brand">
          <span className="brand-mark">W</span>
          <span>workmind<span className="brand-ai">.ai</span></span>
        </div>
        <div className="workspace-label">WORKSPACE</div>
        <div className="workspace-card">
          <div className="workspace-icon">⌂</div>
          <div>
            <strong>Your organization</strong>
            <span>{session.role} account</span>
          </div>
          <span className="online-dot" />
        </div>
        <div className="sidebar-section-label">WORKSPACE TOOLS</div>
        <div className="nav-item active"><span className="nav-icon">✳</span> Knowledge assistant</div>
        <div className="sidebar-bottom">
          <div className="security-note">
            <span className="security-icon">⌑</span>
            <div><strong>Organization scoped</strong><span>Your answers use your workspace's documents.</span></div>
          </div>
          <div className="profile-row">
            <div className="avatar">{email.slice(0, 1).toUpperCase()}</div>
            <div className="profile-copy"><strong>{email}</strong><span>{session.role}</span></div>
            <button className="icon-button" onClick={signOut} title="Sign out" aria-label="Sign out">↗</button>
          </div>
        </div>
      </aside>

      <main className="main-panel">
        <header className="topbar">
          <div>
            <div className="breadcrumb">Workspace <span>/</span> Knowledge assistant</div>
            <h1>Knowledge assistant</h1>
          </div>
          <div className="topbar-actions">
            <select className="history-select" value={activeConversationId ?? ""} onChange={event => event.target.value && openConversation(event.target.value)} disabled={historyBusy || conversations.length === 0}>
              <option value="">{historyBusy ? "Loading..." : "Recent conversations"}</option>
              {conversations.map(item => <option key={item.id} value={item.id}>{item.title}</option>)}
            </select>
            <button className="topbar-signout" onClick={startNewConversation}>New chat</button>
            <div className="topbar-status"><span className="online-dot" /> Workspace connected</div>
            <button className="topbar-signout" onClick={signOut}>Sign out</button>
          </div>
        </header>

        <div className="content-grid">
          <section className="chat-section">
            <div className="section-heading">
              <div>
                <span className="eyebrow">ASK YOUR COMPANY KNOWLEDGE</span>
                <h2>What would you like to know?</h2>
                <p>Ask a question. WorkMind searches your organization's indexed documents and cites the source pages.</p>
              </div>
              <div className="assistant-avatar">✳</div>
            </div>

            <div className="chat-card">
              {messages.length === 0 ? (
                <div className="empty-chat">
                  <div className="empty-icon">✳</div>
                  <h3>Your knowledge, one question away.</h3>
                  <p>Start with a question about company policies, processes, or internal documentation.</p>
                  <div className="suggestion-list">
                    {["How many days of annual leave do employees receive?", "What is the process for requesting remote work?", "Summarize the employee onboarding steps."].map(item => (
                      <button key={item} className="suggestion" onClick={() => setQuestion(item)}>{item}<span>↗</span></button>
                    ))}
                  </div>
                </div>
              ) : (
                <div className="message-list">
                  {messages.map(message => (
                    <article key={message.id} className={`message ${message.role}`}>
                      <div className="message-avatar">{message.role === "assistant" ? "✳" : email.slice(0, 1).toUpperCase()}</div>
                      <div className="message-body">
                        <div className="message-author">{message.role === "assistant" ? "WorkMind AI" : "You"}</div>
                        <p>{message.text}</p>
                        {message.citations && message.citations.length > 0 && (
                          <div className="citation-list">
                            <span className="citation-label">SOURCES</span>
                            {message.citations.map(citation => (
                              <div className="citation" key={citation.sourceId + citation.documentId + citation.pageNumber}>
                                <span className="citation-source">{citation.sourceId}</span>
                                <span>{citation.filename}</span>
                                <span className="citation-page">Page {citation.pageNumber}</span>
                              </div>
                            ))}
                          </div>
                        )}
                      </div>
                    </article>
                  ))}
                  {chatBusy && <div className="thinking"><span className="thinking-dots"><i /><i /><i /></span> Searching documents and preparing an answer...</div>}
                </div>
              )}
              {pendingLeaveRequests.length > 0 && (
                <div className="pending-actions">
                  <div className="pending-actions-heading">Awaiting your confirmation</div>
                  {pendingLeaveRequests.map(item => (
                    <div className="pending-action-card" key={item.id}>
                      <div className="pending-action-icon">✓</div>
                      <div className="pending-action-copy">
                        <strong>Leave request draft</strong>
                        <span>{item.startDate} to {item.endDate}</span>
                        <p>{item.reason}</p>
                        <small>Expires {new Date(item.expiresAt).toLocaleString()}</small>
                      </div>
                      <div className="pending-action-buttons">
                        <button type="button" className="confirm-action-button" disabled={pendingActionBusyId !== null} onClick={() => confirmPendingLeave(item.id)}>
                          {pendingActionBusyId === item.id ? "Working..." : "Confirm"}
                        </button>
                        <button type="button" className="cancel-action-button" disabled={pendingActionBusyId !== null} onClick={() => cancelPendingLeave(item.id)}>Cancel</button>
                      </div>
                    </div>
                  ))}
                </div>
              )}
              <form className="composer" onSubmit={submitQuestion}>
                <textarea value={question} onChange={event => setQuestion(event.target.value)} placeholder="Ask a question about your company..." rows={2} maxLength={4000} disabled={chatBusy} />
                <div className="composer-footer">
                  <span>Answers are grounded in indexed company documents.</span>
                  <button className="send-button" disabled={!question.trim() || chatBusy} aria-label="Send question">{chatBusy ? "…" : "↑"}</button>
                </div>
              </form>
            </div>
          </section>

          <aside className="knowledge-panel">
            <div className="panel-heading">
              <div>
                <span className="eyebrow">KNOWLEDGE BASE</span>
                <h3>Company documents</h3>
              </div>
              <span className="count-pill">{uploadedDocument ? "1 recent" : "Ready"}</span>
            </div>
            <p className="panel-description">Upload a text-based PDF to make its contents searchable by your team.</p>
            {(session.role === "OWNER" || session.role === "ADMIN") ? (
              <form className="upload-card" onSubmit={submitUpload}>
                <div className="upload-icon">↑</div>
                <strong>Add a PDF document</strong>
                <span>PDF only · up to 10 MB · 200 pages</span>
                <input ref={fileInput} type="file" accept="application/pdf" required />
                <button className="secondary-button full-button" disabled={uploadBusy}>{uploadBusy ? "Uploading and indexing..." : "Upload document"}</button>
              </form>
            ) : (
              <div className="upload-card"><strong>Document uploads are managed by an Owner or Admin.</strong></div>
            )}
            {uploadedDocument && (
              <div className={`document-result ${uploadedDocument.status === "INDEXED" ? "success" : "warning"}`}>
                <div className="document-file-icon">PDF</div>
                <div className="document-copy">
                  <strong>{uploadedDocument.filename}</strong>
                  <span>{uploadedDocument.pageCount} pages · {uploadedDocument.chunkCount} chunks</span>
                  <small>{uploadedDocument.status.replace("_", " ")}</small>
                </div>
              </div>
            )}
            <div className="privacy-card">
              <div className="privacy-icon">⌑</div>
              <div><strong>Private to your organization</strong><p>Search is scoped to the organization in your signed-in session.</p></div>
            </div>
            <div className="panel-footnote">Scanned PDFs and image-only documents are not supported yet.</div>
          </aside>
        </div>
        {(error || notice) && (
          <div className="toast-region">
            {error && <div className="alert error">{error}<button onClick={() => setError("")}>×</button></div>}
            {notice && <div className="alert success">{notice}<button onClick={() => setNotice("")}>×</button></div>}
          </div>
        )}
      </main>
    </div>
  );
}
