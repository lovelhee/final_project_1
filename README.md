# 🍣 LastTable

**LastTable**은 O2O 스시 오마카세 예약 앱으로,
일반 예약뿐 아니라 취소된 예약을 할인된 가격으로 재판매하는 ‘라스트 테이블 예약’을 중심으로 운영됩니다.

오마카세 특성상 갑작스러운 취소는 매장에 큰 손실이 되기 때문에,
LastTable은 취소 시점에 따라 합리적인 할인율을 적용해 새로운 고객에게 다시 예약 기회를 제공합니다.

<br>

## 🧾 라스트 테이블 예약 정책

| 취소 시점        | 할인율    |
| ------------ | ------ |
| 방문 3일 이내 취소  | 15% 할인 |
| 방문 1일 이내 취소  | 20% 할인 |
| 방문 6시간 이내 취소 | 30% 할인 |

이렇게 재판매되는 예약을 **라스트 테이블 예약**이라고 부릅니다.

<br>

## 🔍 예약 유형 비교

| 구분    | 일반 예약 | 라스트 테이블 예약 |
| ----- | ----- | ---------- |
| 예약 대상 | 신규 예약 | 취소된 예약 인수  |
| 날짜/시간 | 선택 가능 | 고정         |
| 인원 수  | 선택 가능 | 고정         |
| 가격    | 정상가   | 할인 적용      |

<br>

## 👤 회원 기능

### 0. 회원가입

* 이메일 중복 확인
* 비밀번호 6자 이상 유효성 검증

<img src="./screenshots/join.jpg" width="180">
<img src="./screenshots/join_2.jpg" width="180">
<img src="./screenshots/join_3.jpg" width="180">
<img src="./screenshots/join_4.jpg" width="180">
<img src="./screenshots/join_5.jpg" width="180">

<br>


### 1. 로그인

* 이메일 로그인
* 구글 소셜 로그인 지원

### 2. 로그아웃

* 마이페이지에서 로그아웃 가능

<img src="./screenshots/login.jpg" width="180">
<img src="./screenshots/login_2.jpg" width="180">

### 3. 문의하기

* 매장으로 바로 전화 연결

<img src="./screenshots/call.jpg" width="180">



<br>

## 🏠 홈 화면

* 상단 바

  * 📍 **지도 버튼**: Google Map을 열어 현재 위치 → 매장까지 길찾기 제공
  * 🔔 **알림 버튼**: 지난 알림 내역 확인 가능

* 이벤트 배너 확인

* 오늘의 재료 확인

* 라스트 테이블 예약 리스트 노출

  * 아이템 클릭 시 바로 예약 화면으로 이동

<img src="./screenshots/home.jpg" width="180">
<img src="./screenshots/home_2.jpg" width="180">

<img src="./screenshots/map.jpg" width="180">
<img src="./screenshots/notification.jpg" width="180">


<br>

## 📅 예약 화면

* 메뉴 리스트 확인 가능
* TopBar 아이콘이 **장바구니 아이콘**으로 변경

### 메뉴 선택 방식

* **코스 메뉴 선택** → 예약 상세 화면 이동
* **단품 메뉴 선택** → 장바구니 담기 다이얼로그 표시

### 장바구니 주문

* 단품 주문 가능
* 주문 완료 시 알림 수신

### 🤖 사장님께 메뉴 추천 받기 (AI 기능)

아래 정보를 선택 후 추천 버튼 클릭:

* 방문 시간
* 예산 범위
* 선호 식재료

선택된 정보를 기반으로 AI가 메뉴를 추천

<img src="./screenshots/reservation.jpg" width="180">
<img src="./screenshots/reservation_2.jpg" width="180">

<img src="./screenshots/order_single.jpg" width="180">
<img src="./screenshots/shoppingcart.jpg" width="180">
<img src="./screenshots/shoppingcart_2.jpg" width="180">


<img src="./screenshots/ai_api.jpg" width="180">
<img src="./screenshots/ai_api_2.jpg" width="180">

<br>

## 📋 예약 상세 화면

* 각 메뉴에 포함된 **라스트 테이블 예약 내역** 확인 가능

### 예약 방식

* **일반 예약**

  * 날짜 / 시간 / 인원 수 선택 후 예약

* **라스트 테이블 예약**

  * 기존 취소 예약을 인수하는 방식
  * ⏰ 시간, 👥 인원 수 고정

* 예약 완료 시 알림 수신

<img src="./screenshots/reservation_detail.jpg" width="180">
<img src="./screenshots/reservation_detail_2.jpg" width="180">


<br>

## 🔥 라스트 테이블 화면

* 할인 적용된 라스트 테이블 예약 리스트 확인
* 아이템 클릭 시 즉시 할인된 가격으로 예약 가능

<img src="./screenshots/lasttable.jpg" width="180">
<img src="./screenshots/lasttable_2.jpg" width="180">
<img src="./screenshots/lasttable_3.jpg" width="180">

<br>

## 💬 챗봇 (사장님 AI)

* 코스에 포함된 메뉴 확인
* 재료 변경 가능 여부 확인
* 알레르기 정보 안내

<img src="./screenshots/chatbot.jpg" width="180">
<img src="./screenshots/chatbot_2.jpg" width="180">
<img src="./screenshots/chatbot_3.jpg" width="180">
<img src="./screenshots/chatbot_4.jpg" width="180">
<img src="./screenshots/chatbot_5.jpg" width="180">
<img src="./screenshots/chatbot_6.jpg" width="180">
<img src="./screenshots/chatbot_7.jpg" width="180">

<br>


## 👤 마이 페이지

* 내 정보 조회
* 이름 변경 가능
* 로그아웃

### 내 예약 관리

* 예약 내역 조회
* 예약 취소 가능

<img src="./screenshots/mypage.jpg" width="180">
<img src="./screenshots/mypage_2.jpg" width="180">
<img src="./screenshots/mypage_3.jpg" width="180">
<img src="./screenshots/mypage_4.jpg" width="180">
<img src="./screenshots/mypage_5.jpg" width="180">
<img src="./screenshots/mypage_6.jpg" width="180">

<br>

## 🔔 알림 시스템

* 예약 완료 시 알림
* 단품 주문 완료 시 알림
* 라스트 테이블 예약 인수 완료 알림

<br>

## 🛠 기술 스택

* **Android**: Kotlin, Jetpack Compose
* **Architecture**: Feature 기반 모듈 구조
* **Network**: Retrofit
* **Backend**: MyBatis
* **External API**: Google Map API
* **AI**: 메뉴 추천 AI, 사장님 챗봇

<br>

## ✨ 기대 효과

* 매장의 취소 손실 최소화
* 사용자에게 합리적인 가격의 오마카세 경험 제공
* AI 기반 추천으로 예약 진입 장벽 감소

<br>

**LastTable — 취소를 기회로, 최고의 오마카세 경험을 연결하다** 🍣

## 로컬 설정

`LastTable/local.properties`에 SSAFY GMS 키를 추가한 뒤 빌드합니다.

```properties
GMS_KEY=발급받은_GMS_키
```
