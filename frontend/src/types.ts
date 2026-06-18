export interface AiProvider {
  id: number
  name: string
  apiBaseUrl: string
  apiKeyMasked: string
  keyRotatedAt?: string
  modelName: string
  temperature: number
  maxTokens: number
  timeoutSeconds: number
  priority: number
  status: number
  createdAt: string
  updatedAt: string
}

export interface SearchProvider {
  id: number
  name: string
  apiUrl: string
  apiKeyMasked: string
  keyRotatedAt?: string
  providerType: string
  dailyLimit: number
  priority: number
  status: number
  createdAt: string
  updatedAt: string
}

export interface DataSource {
  id: number
  name: string
  sourceType: string
  apiUrl?: string
  apiKeyMasked: string
  keyRotatedAt?: string
  authType: string
  requestMethod: string
  headersJson?: string
  paramsJson?: string
  rateLimitPerMinute: number
  priority: number
  status: number
  remark?: string
  createdAt: string
  updatedAt: string
}

export interface AnalysisTemplate {
  id: number
  name: string
  templateType: string
  scene: string
  title: string
  content: string
  variablesJson?: string
  outputFormat: string
  version: number
  defaultFlag: number
  status: number
  remark?: string
  createdAt: string
  updatedAt: string
}

export interface OperationLog {
  id: number
  operatorId?: number
  operatorName?: string
  module: string
  action: string
  targetType?: string
  targetId?: number
  summary?: string
  beforeJson?: string
  afterJson?: string
  ipAddress?: string
  userAgent?: string
  traceId?: string
  success: number
  errorMessage?: string
  createdAt: string
}

export interface AiCallLog {
  id: number
  providerId?: number
  providerName?: string
  agentId?: number
  agentName?: string
  matchId?: number
  requestId?: string
  promptTokens: number
  completionTokens: number
  totalTokens: number
  latencyMs: number
  success: number
  errorMessage?: string
  createdAt: string
}

export interface AiCallLogSummary {
  totalCalls: number
  successCalls: number
  failedCalls: number
  successRate: number
  totalTokens: number
  promptTokens: number
  completionTokens: number
  averageLatencyMs: number
}

export interface ConnectionTestResult {
  success: boolean
  latencyMs: number
  message: string
  checkedAt: string
}

export interface RbacUser {
  id: number
  username: string
  nickname?: string
  status: number
  lastLoginAt?: string
  roleIds: number[]
  roleNames: string[]
  createdAt: string
  updatedAt: string
}

export interface RbacRole {
  id: number
  roleCode: string
  roleName: string
  description?: string
  status: number
  permissionIds: number[]
  createdAt: string
  updatedAt: string
}

export interface RbacPermission {
  id: number
  permissionCode: string
  permissionName: string
  permissionType: string
  parentId?: number
  routePath?: string
  apiPattern?: string
  sortOrder: number
  status: number
}

export interface AiAgent {
  id: number
  name: string
  providerId: number
  systemPrompt: string
  userPromptTemplate: string
  outputFormat: string
  sortOrder: number
  status: number
  createdAt: string
  updatedAt: string
}

export interface MatchItem {
  id: number
  externalId?: string
  leagueId?: number
  leagueName: string
  season?: string
  matchTime: string
  homeTeamId?: number
  awayTeamId?: number
  homeTeam: string
  awayTeam: string
  status: string
  homeScore?: number
  awayScore?: number
  createdAt?: string
  updatedAt?: string
  latestOdds?: LatestOdds | null
  dataBundle?: MatchDataBundle
  riskNotice?: string
  confidenceScore?: number
  riskLevel?: string
  predictionDirection?: string
}

export interface LatestOdds {
  matchId: number
  oddsType: string
  marketName?: string
  homeWin?: number
  draw?: number
  awayWin?: number
  homeLine?: number
  awayLine?: number
  handicap?: number
  overUnderLine?: number
  overOdds?: number
  underOdds?: number
  source?: string
  changeDirection?: string
  collectTime?: string
}

export interface MatchOdds {
  id: number
  matchId: number
  oddsType: string
  marketName?: string
  homeWin?: number
  draw?: number
  awayWin?: number
  homeLine?: number
  awayLine?: number
  handicap?: number
  overUnderLine?: number
  overOdds?: number
  underOdds?: number
  source?: string
  changeDirection?: string
  collectTime: string
  createdAt: string
}

export interface League {
  id: number
  country?: string
  name: string
  levelName?: string
  season?: string
  logoUrl?: string
  status: number
  createdAt: string
  updatedAt: string
}

export interface Team {
  id: number
  leagueId?: number
  leagueName?: string
  name: string
  shortName?: string
  country?: string
  city?: string
  logoUrl?: string
  ranking?: number
  points?: number
  formText?: string
  status: number
  createdAt: string
  updatedAt: string
}

export interface Player {
  id: number
  teamId: number
  teamName?: string
  name: string
  position?: string
  shirtNumber?: number
  nationality?: string
  status: string
  createdAt: string
  updatedAt: string
}

export interface Injury {
  id: number
  matchId: number
  teamId?: number
  teamName?: string
  playerId?: number
  playerName: string
  reason?: string
  impactLevel?: string
  expectedReturnAt?: string
  status: string
  source?: string
  createdAt: string
  updatedAt: string
}

export interface MatchNews {
  id: number
  matchId: number
  teamId?: number
  teamName?: string
  title: string
  url?: string
  source?: string
  summary?: string
  sentiment?: string
  impactLevel?: string
  keywords?: string
  publishedAt?: string
  createdAt: string
  updatedAt: string
}

export interface HeadToHeadRecord {
  id: number
  homeTeamId?: number
  awayTeamId?: number
  homeTeam: string
  awayTeam: string
  leagueName?: string
  matchTime: string
  homeScore?: number
  awayScore?: number
  result?: string
  createdAt: string
  updatedAt: string
}

export interface RecentForm {
  id: number
  teamId?: number
  teamName: string
  leagueName?: string
  matchTime: string
  opponentName: string
  homeAway?: string
  goalsFor?: number
  goalsAgainst?: number
  result?: string
  createdAt: string
  updatedAt: string
}

export interface MatchDataBundle {
  homeTeam?: Team | null
  awayTeam?: Team | null
  news: MatchNews[]
  injuries: Injury[]
  headToHead: HeadToHeadRecord[]
  homeRecentForms: RecentForm[]
  awayRecentForms: RecentForm[]
}

export interface Report {
  id: number
  matchId: number
  reportContent: string
  structuredJson?: string
  homeWinProbability?: number
  drawProbability?: number
  awayWinProbability?: number
  predictedScore?: string
  predictionDirection?: string
  recommendation?: string
  keyFactors?: string[]
  confidenceScore?: number
  riskLevel?: string
  complianceStatus: string
  rejectReason?: string
  complianceDetailJson?: string
  humanConfirmed?: number
  status: string
  generatedAt?: string
  publishedAt?: string
  reviewRequestedAt?: string
  reviewedAt?: string
  createdAt: string
  updatedAt: string
}

export interface AiCallLog {
  id: number
  providerId?: number
  providerName?: string
  modelName?: string
  agentId?: number
  agentName?: string
  matchId?: number
  requestId?: string
  promptTokens: number
  completionTokens: number
  totalTokens: number
  unitPrice?: number
  estimatedCost?: number
  retryCount?: number
  retriable?: number
  latencyMs: number
  success: number
  errorMessage?: string
  createdAt: string
}

export interface AiCallLogSummary {
  totalCalls: number
  successCalls: number
  failedCalls: number
  successRate: number
  totalTokens: number
  promptTokens: number
  completionTokens: number
  averageLatencyMs: number
  totalEstimatedCost?: number
  providerBreakdown?: AiCallLogProviderCost[]
}

export interface AiCallLogProviderCost {
  providerId: number
  providerName?: string
  calls: number
  totalTokens: number
  estimatedCost?: number
}

export interface AccuracyOverview {
  totalReports: number
  evaluatedReports: number
  winDrawWinHitRate: number
  scoreHitRate: number
  anyHitRate: number
  averageConfidence: number
  wilsonLower: number
  wilsonUpper: number
  riskDistribution: AccuracyRiskDistribution
}

export interface AccuracyRiskDistribution {
  low: number
  medium: number
  high: number
  raw: Record<string, number>
}

export interface AccuracyBreakdownItem {
  dimension: string
  sampleSize: number
  winDrawWinHitRate: number
  scoreHitRate: number
  anyHitRate: number
  wilsonLower: number
  wilsonUpper: number
}

export interface AccuracyRecord {
  id: number
  reportId: number
  matchId: number
  leagueName?: string
  homeTeam?: string
  awayTeam?: string
  predictionDirection?: string
  predictedScore?: string
  confidenceScore?: number
  riskLevel?: string
  actualResult?: string
  actualScore?: string
  winDrawWinHit?: number
  scoreHit?: number
  anyHit?: number
  status: string
  evaluatedAt?: string
  recommendation?: string
}

export interface BiasAnalysis {
  brierScore: number
  overConfidence: number
  coldMissRate: number
  highConfidenceSamples: number
  highRiskSamples: number
}

export interface OverviewDashboard {
  todayMatches: number
  pendingReports: number
  publishedToday: number
  failedRuns: number
  totalRuns: number
  failureRate: number
  recentReports: DashboardReportItem[]
  recentRuns: DashboardRunItem[]
  aiCallSummary: DashboardAiCallSummary
}

export interface DashboardReportItem {
  id: number
  matchId: number
  homeTeam?: string
  awayTeam?: string
  leagueName?: string
  status: string
  predictionDirection?: string
  confidenceScore?: number
  createdAt: string
}

export interface DashboardRunItem {
  id: number
  jobId: number
  jobCode: string
  status: string
  successCount: number
  failureCount: number
  durationMs: number
  errorMessage?: string
  startTime: string
}

export interface DashboardAiCallSummary {
  totalCalls: number
  failedCalls: number
  estimatedCost: number
}

export interface AppUser {
  id: number
  username?: string
  email?: string
  phone?: string
  nickname?: string
  avatarUrl?: string
  membershipLevel?: 'free' | 'member' | 'premium'
  lastLoginAt?: string
}

export interface UserLoginResponse {
  token: string
  tokenType: string
  expiresInSeconds: number
  profile: AppUser
}

export interface FavoriteMatch {
  id: number
  matchId: number
  createdAt: string
}

export interface CrawlerJob {
  id: number
  jobCode: string
  jobName: string
  jobType: string
  dataSourceId?: number
  searchProviderId?: number
  cronExpression?: string
  enabled: number
  priority: number
  timeoutSeconds: number
  maxRetry: number
  paramsJson?: string
  remark?: string
  lastRunAt?: string
  lastRunStatus?: string
  lastRunId?: number
  createdAt: string
  updatedAt: string
}

export interface CrawlerJobRun {
  id: number
  jobId: number
  jobCode: string
  triggerType: string
  startTime: string
  endTime?: string
  durationMs: number
  status: string
  retryCount: number
  successCount: number
  failureCount: number
  message?: string
  errorMessage?: string
  traceId?: string
  createdAt: string
}
