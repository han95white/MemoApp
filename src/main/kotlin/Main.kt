import java.util.Scanner
import java.io.File // 파일을 다루기 위한 도구를 불러옵니다.

/**
 * 메모의 정보를 저장하는 데이터 클래스입니다.
 */
data class Memo(
    val id: Int,
    var title: String,
    var content: String
)

fun main() {
    val scanner = Scanner(System.`in`)
    val memoList = mutableListOf<Memo>()
    var nextId = 1
    
    // 데이터를 저장할 파일의 이름입니다.
    val fileName = "memos.txt"
    val memoFile = File(fileName)

    // [파일 읽기] 프로그램이 시작될 때 기존에 저장된 메모가 있는지 확인합니다.
    if (memoFile.exists()) {
        println("저장된 데이터를 불러오는 중...")
        // 파일의 모든 줄을 읽어옵니다.
        memoFile.readLines().forEach { line ->
            // 각 줄은 "번호|제목|내용" 형식으로 되어 있으므로 '|'를 기준으로 나눕니다.
            val parts = line.split("|")
            if (parts.size == 3) {
                val id = parts[0].toInt()
                val title = parts[1]
                val content = parts[2]
                memoList.add(Memo(id, title, content))
                // 다음에 만들 메모의 번호를 겹치지 않게 갱신합니다.
                if (id >= nextId) nextId = id + 1
            }
        }
        println("${memoList.size}개의 메모를 불러왔습니다.")
    }

    /**
     * [파일 저장 함수] 현재 메모 목록을 파일에 기록합니다.
     * 메모를 작성, 수정, 삭제할 때마다 이 함수를 호출하여 최신 상태를 유지합니다.
     */
    fun saveToFile() {
        // 모든 메모를 "번호|제목|내용" 형태의 문장으로 바꿉니다.
        val data = memoList.joinToString("\n") { "${it.id}|${it.title}|${it.content}" }
        // 준비된 문장을 파일에 덮어씁니다.
        memoFile.writeText(data)
    }

    println("=== 파일 저장 기능이 추가된 메모장 앱 ===")

    while (true) {
        println("\n[메뉴를 선택하세요]")
        println("1. 작성 | 2. 목록 | 3. 수정 | 4. 삭제 | 0. 종료")
        print("선택: ")

        val choice = scanner.nextLine()

        when (choice) {
            "1" -> {
                println("\n--- 새 메모 작성 ---")
                print("제목: ")
                val title = scanner.nextLine()
                print("내용: ")
                val content = scanner.nextLine()

                val newMemo = Memo(nextId++, title, content)
                memoList.add(newMemo)
                
                // 메모가 추가되었으므로 파일에 저장합니다.
                saveToFile()
                println("메모가 저장되었습니다!")
            }
            "2" -> {
                println("\n--- 메모 목록 ---")
                if (memoList.isEmpty()) {
                    println("저장된 메모가 없습니다.")
                } else {
                    for (memo in memoList) {
                        println("[${memo.id}] 제목: ${memo.title}")
                    }
                }
            }
            "3" -> {
                println("\n--- 메모 수정 ---")
                print("수정할 메모의 번호(ID)를 입력하세요: ")
                val id = scanner.nextLine().toIntOrNull()
                val memo = memoList.find { it.id == id }

                if (memo != null) {
                    print("새 제목: ")
                    memo.title = scanner.nextLine()
                    print("새 내용: ")
                    memo.content = scanner.nextLine()
                    
                    // 메모가 수정되었으므로 파일에 저장합니다.
                    saveToFile()
                    println("메모가 수정되었습니다!")
                } else {
                    println("해당 번호의 메모를 찾을 수 없습니다.")
                }
            }
            "4" -> {
                println("\n--- 메모 삭제 ---")
                print("삭제할 메모의 번호(ID)를 입력하세요: ")
                val id = scanner.nextLine().toIntOrNull()
                if (memoList.removeIf { it.id == id }) {
                    // 메모가 삭제되었으므로 파일에 저장합니다.
                    saveToFile()
                    println("메모가 삭제되었습니다!")
                } else {
                    println("해당 번호의 메모를 찾을 수 없습니다.")
                }
            }
            "0" -> {
                println("프로그램을 종료합니다.")
                break
            }
            else -> println("잘못된 입력입니다.")
        }
    }
}
